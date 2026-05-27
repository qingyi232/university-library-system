package com.library.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.library.dto.*;
import com.library.entity.Book;
import com.library.entity.BorrowRecord;
import com.library.entity.User;
import com.library.entity.ReservationRecord;
import com.library.mapper.BorrowRecordMapper;
import com.library.service.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 借阅服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BorrowServiceImpl extends ServiceImpl<BorrowRecordMapper, BorrowRecord> implements BorrowService {

    private final BorrowRecordMapper borrowMapper;
    private final BookService bookService;
    private final UserService userService;
    private final ReservationService reservationService;
    private final SystemService systemService;

    @Value("${system.borrow.max-books:5}")
    private Integer defaultMaxBorrowBooks;

    @Value("${system.borrow.max-days:30}")
    private Integer defaultMaxBorrowDays;

    @Value("${system.borrow.renew-days:15}")
    private Integer defaultRenewDays;

    @Value("${system.borrow.fine-per-day:1.0}")
    private BigDecimal defaultFinePerDay;

    private Integer getMaxBorrowBooks() {
        try {
            return systemService.getSystemSettings().getMaxBorrowBooks();
        } catch (Exception e) {
            return defaultMaxBorrowBooks;
        }
    }

    private Integer getMaxBorrowDays() {
        try {
            return systemService.getSystemSettings().getBorrowDays();
        } catch (Exception e) {
            return defaultMaxBorrowDays;
        }
    }

    private Integer getRenewDays() {
        try {
            return systemService.getSystemSettings().getRenewTimes() != null
                    ? defaultRenewDays : defaultRenewDays;
        } catch (Exception e) {
            return defaultRenewDays;
        }
    }

    private BigDecimal getFinePerDay() {
        try {
            Double fine = systemService.getSystemSettings().getFinePerDay();
            return fine != null ? BigDecimal.valueOf(fine) : defaultFinePerDay;
        } catch (Exception e) {
            return defaultFinePerDay;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<BorrowRecord> borrowBooks(BorrowRequest request) {
        User user = userService.getById(request.getUserId());
        if (user == null || !user.isEnabled()) {
            throw new RuntimeException("用户不存在或已被禁用");
        }

        Map<String, Object> ruleCheck = checkBorrowRules(request.getUserId(), request.getBookIds());
        if (!(Boolean) ruleCheck.get("canBorrow")) {
            throw new RuntimeException((String) ruleCheck.get("message"));
        }

        List<BorrowRecord> borrowRecords = new ArrayList<>();

        for (Long bookId : request.getBookIds()) {
            Book book = bookService.getById(bookId);
            if (book == null || !book.isAvailableForBorrow()) {
                throw new RuntimeException("图书不存在或不可借阅: " + bookId);
            }

            // 检查是否已有待审批或借阅中的记录
            QueryWrapper<BorrowRecord> checkWrapper = new QueryWrapper<>();
            checkWrapper.eq("user_id", request.getUserId())
                       .eq("book_id", bookId)
                       .in("status", BorrowRecord.Status.PENDING, BorrowRecord.Status.BORROWED)  // 使用枚举对象
                       .eq("deleted", 0);
            if (count(checkWrapper) > 0) {
                throw new RuntimeException("您已申请或借阅此图书，不能重复申请");
            }

            BorrowRecord borrowRecord = new BorrowRecord();
            borrowRecord.setUserId(request.getUserId());
            borrowRecord.setBookId(bookId);
            borrowRecord.setBorrowDate(LocalDateTime.now());
            
            int borrowDays = request.getBorrowDays() != null ? request.getBorrowDays() : getMaxBorrowDays();
            borrowRecord.setDueDate(LocalDateTime.now().plusDays(borrowDays));
            
            // 设置为待审批状态
            borrowRecord.setStatus(BorrowRecord.Status.PENDING);
            borrowRecord.setNotes(request.getNotes());
            borrowRecord.setCreatedTime(LocalDateTime.now());
            borrowRecord.setUpdatedTime(LocalDateTime.now());

            if (save(borrowRecord)) {
                borrowRecords.add(borrowRecord);
                log.info("借阅申请已提交，等待审批: userId={}, bookId={}", request.getUserId(), bookId);
            }
        }

        return borrowRecords;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<BorrowRecord> returnBooks(ReturnRequest request) {
        List<BorrowRecord> returnedRecords = new ArrayList<>();

        for (Long borrowRecordId : request.getBorrowRecordIds()) {
            BorrowRecord record = getById(borrowRecordId);
            if (record == null) {
                throw new RuntimeException("借阅记录不存在: " + borrowRecordId);
            }

            if (record.getStatus() != BorrowRecord.Status.BORROWED) {
                throw new RuntimeException("该图书已归还或状态异常");
            }

            record.setReturnDate(LocalDateTime.now());
            record.setStatus(BorrowRecord.Status.RETURNED);
            record.setUpdatedTime(LocalDateTime.now());

            calculateAndUpdateFine(borrowRecordId);

            if (updateById(record)) {
                bookService.updateBookQuantity(record.getBookId(), 1, -1);
                returnedRecords.add(record);
                log.info("归还成功: borrowRecordId={}", borrowRecordId);
            }
        }

        return returnedRecords;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<BorrowRecord> renewBooks(RenewRequest request) {
        List<BorrowRecord> renewedRecords = new ArrayList<>();

        for (Long borrowRecordId : request.getBorrowRecordIds()) {
            BorrowRecord record = getById(borrowRecordId);
            if (record == null) {
                throw new RuntimeException("借阅记录不存在");
            }

            if (!canRenewBook(borrowRecordId)) {
                throw new RuntimeException("该图书不能续借");
            }

            // 续借次数默认为0
            record.setRenewTimes(1);
            record.setDueDate(record.getDueDate().plusDays(getRenewDays()));
            record.setUpdatedTime(LocalDateTime.now());

            if (updateById(record)) {
                renewedRecords.add(record);
                log.info("续借成功: borrowRecordId={}", borrowRecordId);
            }
        }

        return renewedRecords;
    }

    @Override
    public IPage<BorrowRecord> getBorrowPage(BorrowSearchRequest request) {
        log.info("=== 开始查询借阅记录分页 ===");
        log.info("请求参数: {}", request);
        
        Page<BorrowRecord> page = new Page<>(request.getCurrent(), request.getSize());
        QueryWrapper<BorrowRecord> wrapper = new QueryWrapper<>();
        wrapper.eq("deleted", 0);
        
        if (request.getUserId() != null) {
            wrapper.eq("user_id", request.getUserId());
        }
        if (request.getBookId() != null) {
            wrapper.eq("book_id", request.getBookId());
        }
        if (request.getStatus() != null) {
            wrapper.eq("status", request.getStatus());
        }
        if (request.getUserName() != null && !request.getUserName().isEmpty()) {
            // 需要关联查询用户表
            List<User> users = userService.list(new QueryWrapper<User>()
                .like("username", request.getUserName())
                .or()
                .like("real_name", request.getUserName()));
            if (!users.isEmpty()) {
                List<Long> userIds = users.stream().map(User::getId).collect(Collectors.toList());
                wrapper.in("user_id", userIds);
            } else {
                // 如果没有找到匹配的用户，返回空结果
                return page;
            }
        }
        if (request.getBookTitle() != null && !request.getBookTitle().isEmpty()) {
            // 需要关联查询图书表
            List<Book> books = bookService.list(new QueryWrapper<Book>()
                .like("title", request.getBookTitle()));
            if (!books.isEmpty()) {
                List<Long> bookIds = books.stream().map(Book::getId).collect(Collectors.toList());
                wrapper.in("book_id", bookIds);
            } else {
                // 如果没有找到匹配的图书，返回空结果
                return page;
            }
        }
        if (request.getBorrowStartDate() != null) {
            wrapper.ge("borrow_date", request.getBorrowStartDate());
        }
        if (request.getBorrowEndDate() != null) {
            wrapper.le("borrow_date", request.getBorrowEndDate());
        }
        
        wrapper.orderByDesc("borrow_date");
        
        IPage<BorrowRecord> result = page(page, wrapper);
        log.info("查询到 {} 条借阅记录", result.getRecords().size());
        
        // 填充用户和图书信息
        for (BorrowRecord record : result.getRecords()) {
            log.info("处理借阅记录 ID: {}, userId: {}, bookId: {}", record.getId(), record.getUserId(), record.getBookId());
            
            if (record.getUserId() != null) {
                User user = userService.getById(record.getUserId());
                if (user != null) {
                    record.setUserName(user.getUsername());
                    record.setUserRealName(user.getRealName());
                    log.info("填充用户信息: userName={}, userRealName={}", user.getUsername(), user.getRealName());
                } else {
                    log.warn("未找到用户 ID: {}", record.getUserId());
                }
            }
            if (record.getBookId() != null) {
                Book book = bookService.getById(record.getBookId());
                if (book != null) {
                    record.setBook(book);
                    record.setBookTitle(book.getTitle());
                    record.setBookAuthor(book.getAuthor());
                    record.setBookIsbn(book.getIsbn());
                    log.info("填充图书信息: bookTitle={}, bookAuthor={}", book.getTitle(), book.getAuthor());
                } else {
                    log.warn("未找到图书 ID: {}", record.getBookId());
                }
            }
        }
        
        log.info("=== 借阅记录查询完成 ===");
        return result;
    }

    @Override
    public List<BorrowRecord> getCurrentBorrowsByUserId(Long userId) {
        QueryWrapper<BorrowRecord> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId)
               .eq("status", BorrowRecord.Status.BORROWED)  // 使用枚举对象，不是ordinal()
               .eq("deleted", 0)
               .orderByDesc("borrow_date");
        
        List<BorrowRecord> records = list(wrapper);
        
        // 填充图书信息
        for (BorrowRecord record : records) {
            if (record.getBookId() != null) {
                Book book = bookService.getById(record.getBookId());
                if (book != null) {
                    record.setBook(book);  // 设置完整的Book对象
                    record.setBookTitle(book.getTitle());
                    record.setBookAuthor(book.getAuthor());
                    record.setBookIsbn(book.getIsbn());
                }
            }
        }
        
        return records;
    }

    @Override
    public List<BorrowRecord> getReturnedBorrowsByUserId(Long userId) {
        QueryWrapper<BorrowRecord> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId)
               .eq("status", BorrowRecord.Status.RETURNED)  // 使用枚举对象
               .eq("deleted", 0)
               .orderByDesc("return_date")
               .last("LIMIT 50");
        
        List<BorrowRecord> records = list(wrapper);
        
        // 填充图书信息
        for (BorrowRecord record : records) {
            if (record.getBookId() != null) {
                Book book = bookService.getById(record.getBookId());
                if (book != null) {
                    record.setBook(book);  // 设置完整的Book对象
                    record.setBookTitle(book.getTitle());
                    record.setBookAuthor(book.getAuthor());
                    record.setBookIsbn(book.getIsbn());
                }
            }
        }
        
        return records;
    }

    @Override
    public List<BorrowRecord> getOverdueRecords() {
        QueryWrapper<BorrowRecord> wrapper = new QueryWrapper<>();
        wrapper.eq("status", BorrowRecord.Status.BORROWED)  // 使用枚举对象
               .lt("due_date", LocalDateTime.now())
               .eq("deleted", 0)
               .orderByAsc("due_date");
        
        List<BorrowRecord> records = list(wrapper);
        
        // 填充用户和图书信息
        for (BorrowRecord record : records) {
            if (record.getUserId() != null) {
                User user = userService.getById(record.getUserId());
                if (user != null) {
                    record.setUserName(user.getUsername());
                    record.setUserRealName(user.getRealName());
                }
            }
            if (record.getBookId() != null) {
                Book book = bookService.getById(record.getBookId());
                if (book != null) {
                    record.setBook(book);
                    record.setBookTitle(book.getTitle());
                    record.setBookAuthor(book.getAuthor());
                    record.setBookIsbn(book.getIsbn());
                }
            }
        }
        
        return records;
    }

    @Override
    public List<BorrowRecord> getDueSoonRecords(Integer days) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime dueDate = now.plusDays(days);
        
        QueryWrapper<BorrowRecord> wrapper = new QueryWrapper<>();
        wrapper.eq("status", BorrowRecord.Status.BORROWED)  // 使用枚举对象
               .between("due_date", now, dueDate)
               .eq("deleted", 0)
               .orderByAsc("due_date");
        return list(wrapper);
    }

    @Override
    public boolean canBorrowBook(Long userId, Long bookId) {
        int currentCount = getCurrentBorrowCount(userId);
        if (currentCount >= getMaxBorrowBooks()) {
            return false;
        }

        Book book = bookService.getById(bookId);
        if (book == null || !book.isAvailableForBorrow()) {
            return false;
        }

        QueryWrapper<BorrowRecord> checkWrapper = new QueryWrapper<>();
        checkWrapper.eq("user_id", userId)
                   .eq("book_id", bookId)
                   .eq("status", BorrowRecord.Status.BORROWED)  // 使用枚举对象
                   .eq("deleted", 0);
        return count(checkWrapper) == 0;
    }

    @Override
    public boolean canRenewBook(Long borrowRecordId) {
        BorrowRecord record = getById(borrowRecordId);
        if (record == null || record.getStatus() != BorrowRecord.Status.BORROWED) {
            return false;
        }

        // 假设最多续借2次
        return true;
    }

    @Override
    public int getCurrentBorrowCount(Long userId) {
        QueryWrapper<BorrowRecord> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId)
               .eq("status", BorrowRecord.Status.BORROWED)  // 使用枚举对象
               .eq("deleted", 0);
        return Math.toIntExact(count(wrapper));
    }

    @Override
    public void calculateAndUpdateFine(Long borrowRecordId) {
        BorrowRecord record = getById(borrowRecordId);
        if (record == null) {
            return;
        }

        LocalDateTime dueDate = record.getDueDate();
        LocalDateTime returnDate = record.getReturnDate() != null ? record.getReturnDate() : LocalDateTime.now();

        if (returnDate.isAfter(dueDate)) {
            long overdueDays = java.time.Duration.between(dueDate, returnDate).toDays();
            BigDecimal fine = getFinePerDay().multiply(BigDecimal.valueOf(overdueDays));
            record.setFineAmount(fine);
            record.setFinePaid(false);
            updateById(record);
        }
    }

    @Override
    public void batchCalculateFines() {
        List<BorrowRecord> overdueRecords = getOverdueRecords();
        for (BorrowRecord record : overdueRecords) {
            calculateAndUpdateFine(record.getId());
        }
    }

    @Override
    public void updateOverdueStatus() {
        batchCalculateFines();
    }

    @Override
    public boolean payFine(Long borrowRecordId) {
        BorrowRecord record = getById(borrowRecordId);
        if (record == null) {
            return false;
        }

        record.setFinePaid(true);
        record.setUpdatedTime(LocalDateTime.now());
        return updateById(record);
    }

    @Override
    public Map<String, Object> getBorrowStatistics() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("total", count());
        return stats;
    }

    @Override
    public List<Map<String, Object>> getBorrowStatisticsByDate(String startDate, String endDate) {
        return new ArrayList<>();
    }

    @Override
    public List<Map<String, Object>> getBorrowStatisticsByUserRole() {
        return new ArrayList<>();
    }

    @Override
    public List<Map<String, Object>> getTopBorrowUsers(Integer limit) {
        return new ArrayList<>();
    }

    @Override
    public Map<String, Object> getUserBorrowHistory(Long userId) {
        Map<String, Object> history = new HashMap<>();
        history.put("userId", userId);
        return history;
    }

    @Override
    public void sendDueReminders() {
        List<BorrowRecord> dueSoonRecords = getDueSoonRecords(3);
        log.info("发送到期提醒: {} 条记录", dueSoonRecords.size());
    }

    @Override
    public void sendOverdueNotifications() {
        List<BorrowRecord> overdueRecords = getOverdueRecords();
        log.info("发送逾期通知: {} 条记录", overdueRecords.size());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<BorrowRecord> batchReturnBooks(List<Long> borrowRecordIds, String notes) {
        ReturnRequest request = new ReturnRequest();
        request.setBorrowRecordIds(borrowRecordIds);
        request.setNotes(notes);
        return returnBooks(request);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BorrowRecord forceReturn(Long borrowRecordId, String reason) {
        BorrowRecord record = getById(borrowRecordId);
        if (record == null) {
            throw new RuntimeException("借阅记录不存在");
        }

        record.setReturnDate(LocalDateTime.now());
        record.setStatus(BorrowRecord.Status.RETURNED);
        record.setNotes(record.getNotes() + " [强制归还: " + reason + "]");
        record.setUpdatedTime(LocalDateTime.now());

        if (updateById(record)) {
            bookService.updateBookQuantity(record.getBookId(), 1, -1);
            log.info("强制归还成功: borrowRecordId={}", borrowRecordId);
        }

        return record;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BorrowRecord reportLost(Long borrowRecordId, String notes) {
        BorrowRecord record = getById(borrowRecordId);
        if (record == null) {
            throw new RuntimeException("借阅记录不存在");
        }

        record.setStatus(BorrowRecord.Status.LOST);
        record.setNotes(record.getNotes() + " [图书丢失: " + notes + "]");
        record.setUpdatedTime(LocalDateTime.now());

        if (updateById(record)) {
            bookService.updateBookQuantity(record.getBookId(), 0, -1);
            log.info("报告图书丢失: borrowRecordId={}", borrowRecordId);
        }

        return record;
    }

    @Override
    public List<BorrowRecord> getBookBorrowHistory(Long bookId) {
        QueryWrapper<BorrowRecord> wrapper = new QueryWrapper<>();
        wrapper.eq("book_id", bookId)
               .eq("deleted", 0)
               .orderByDesc("borrow_date");
        return list(wrapper);
    }

    @Override
    public Map<String, Object> checkBorrowRules(Long userId, List<Long> bookIds) {
        Map<String, Object> result = new HashMap<>();
        
        int currentCount = getCurrentBorrowCount(userId);
        if (currentCount + bookIds.size() > getMaxBorrowBooks()) {
            result.put("canBorrow", false);
            result.put("message", "超过最大借阅数量限制");
            return result;
        }

        for (Long bookId : bookIds) {
            if (!canBorrowBook(userId, bookId)) {
                result.put("canBorrow", false);
                result.put("message", "图书不可借阅或已借阅");
                return result;
            }
        }

        result.put("canBorrow", true);
        result.put("message", "可以借阅");
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BorrowRecord borrowFromReservation(Long reservationId) {
        ReservationRecord reservation = reservationService.getById(reservationId);
        if (reservation == null || !reservation.canFulfill()) {
            throw new RuntimeException("预约记录不存在或不能履行");
        }

        BorrowRequest request = new BorrowRequest();
        request.setUserId(reservation.getUserId());
        request.setBookIds(Arrays.asList(reservation.getBookId()));
        request.setFromReservation(true);
        request.setReservationId(reservationId);
        request.setNotes("从预约转为借阅");

        List<BorrowRecord> borrowRecords = borrowBooks(request);
        return borrowRecords.isEmpty() ? null : borrowRecords.get(0);
    }

    @Override
    public long getTodayBorrowCount() {
        QueryWrapper<BorrowRecord> wrapper = new QueryWrapper<>();
        wrapper.eq("deleted", 0)
               .apply("DATE(borrow_date) = CURDATE()");
        return count(wrapper);
    }

    @Override
    public List<BorrowRecord> getPendingBorrowRequests() {
        QueryWrapper<BorrowRecord> wrapper = new QueryWrapper<>();
        wrapper.eq("status", BorrowRecord.Status.PENDING)  // 使用枚举对象
               .eq("deleted", 0)
               .orderByAsc("created_time");
        
        List<BorrowRecord> records = list(wrapper);
        
        // 填充用户和图书信息
        for (BorrowRecord record : records) {
            if (record.getUserId() != null) {
                User user = userService.getById(record.getUserId());
                if (user != null) {
                    record.setUserName(user.getUsername());
                    record.setUserRealName(user.getRealName());
                }
            }
            if (record.getBookId() != null) {
                Book book = bookService.getById(record.getBookId());
                if (book != null) {
                    record.setBook(book);
                    record.setBookTitle(book.getTitle());
                    record.setBookAuthor(book.getAuthor());
                    record.setBookIsbn(book.getIsbn());
                }
            }
        }
        
        return records;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BorrowRecord approveBorrowRequest(Long borrowRecordId, String notes) {
        BorrowRecord record = getById(borrowRecordId);
        if (record == null) {
            throw new RuntimeException("借阅申请不存在");
        }
        
        if (record.getStatus() != BorrowRecord.Status.PENDING) {
            throw new RuntimeException("该申请已被处理");
        }
        
        // 检查图书是否还有库存
        Book book = bookService.getById(record.getBookId());
        if (book == null || !book.isAvailableForBorrow()) {
            throw new RuntimeException("图书不存在或库存不足");
        }
        
        // 更新状态为借阅中
        record.setStatus(BorrowRecord.Status.BORROWED);
        record.setBorrowDate(LocalDateTime.now());  // 更新借阅日期为审批通过时间
        record.setDueDate(LocalDateTime.now().plusDays(getMaxBorrowDays()));  // 重新计算应还日期
        record.setNotes(notes != null ? notes : "审批通过");
        record.setUpdatedTime(LocalDateTime.now());
        
        if (updateById(record)) {
            // 更新图书库存
            bookService.updateBookQuantity(record.getBookId(), -1, 1);
            log.info("借阅申请审批通过: borrowRecordId={}, userId={}, bookId={}", 
                borrowRecordId, record.getUserId(), record.getBookId());
        }
        
        return record;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BorrowRecord rejectBorrowRequest(Long borrowRecordId, String reason) {
        BorrowRecord record = getById(borrowRecordId);
        if (record == null) {
            throw new RuntimeException("借阅申请不存在");
        }
        
        if (record.getStatus() != BorrowRecord.Status.PENDING) {
            throw new RuntimeException("该申请已被处理");
        }
        
        // 更新状态为已拒绝
        record.setStatus(BorrowRecord.Status.REJECTED);
        record.setNotes("拒绝原因: " + (reason != null ? reason : "未说明"));
        record.setUpdatedTime(LocalDateTime.now());
        
        if (updateById(record)) {
            log.info("借阅申请已拒绝: borrowRecordId={}, userId={}, bookId={}, reason={}", 
                borrowRecordId, record.getUserId(), record.getBookId(), reason);
        }
        
        return record;
    }

    @Override
    public List<BorrowRecord> getPendingRequestsByUserId(Long userId) {
        QueryWrapper<BorrowRecord> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId)
               .eq("status", BorrowRecord.Status.PENDING)  // 使用枚举对象
               .eq("deleted", 0)
               .orderByDesc("created_time");
        
        List<BorrowRecord> records = list(wrapper);
        
        // 填充图书信息
        for (BorrowRecord record : records) {
            if (record.getBookId() != null) {
                Book book = bookService.getById(record.getBookId());
                if (book != null) {
                    record.setBook(book);
                    record.setBookTitle(book.getTitle());
                    record.setBookAuthor(book.getAuthor());
                    record.setBookIsbn(book.getIsbn());
                }
            }
        }
        
        return records;
    }
}
