package com.library.dto;

import com.library.entity.BorrowRecord;
import lombok.Data;
import javax.validation.constraints.Min;

import java.time.LocalDateTime;

/**
 * 借阅记录搜索请求DTO
 * 
 * @author Library Management System
 * @since 2025-01-19
 */
@Data
public class BorrowSearchRequest {

    /**
     * 搜索关键词（用户名、图书名、ISBN等）
     */
    private String keyword;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 图书ID
     */
    private Long bookId;

    /**
     * 借阅状态
     */
    private BorrowRecord.Status status;

    /**
     * 用户名
     */
    private String userName;

    /**
     * 图书标题
     */
    private String bookTitle;

    /**
     * 图书作者
     */
    private String bookAuthor;

    /**
     * ISBN
     */
    private String isbn;

    /**
     * 借阅开始日期
     */
    private LocalDateTime borrowStartDate;

    /**
     * 借阅结束日期
     */
    private LocalDateTime borrowEndDate;

    /**
     * 应还开始日期
     */
    private LocalDateTime dueStartDate;

    /**
     * 应还结束日期
     */
    private LocalDateTime dueEndDate;

    /**
     * 是否逾期
     */
    private Boolean overdue;

    /**
     * 是否有罚金
     */
    private Boolean hasFine;

    /**
     * 是否已支付罚金
     */
    private Boolean finePaid;

    /**
     * 用户角色
     */
    private String userRole;

    /**
     * 图书分类ID
     */
    private Long categoryId;

    /**
     * 排序字段
     */
    private String sortField = "borrow_date";

    /**
     * 排序方向
     */
    private String sortOrder = "desc";

    /**
     * 页码
     */
    @Min(value = 1, message = "页码必须大于0")
    private Integer current = 1;

    /**
     * 每页数量
     */
    @Min(value = 1, message = "每页数量必须大于0")
    private Integer size = 10;

    /**
     * 是否高级搜索
     */
    private Boolean advanced = false;
}
