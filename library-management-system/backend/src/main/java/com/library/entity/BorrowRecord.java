package com.library.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * 借阅记录实体类
 * 
 * @author Library Management System
 * @since 2025-01-17
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("borrow_record")
public class BorrowRecord {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @NotNull(message = "用户ID不能为空")
    private Long userId;

    @NotNull(message = "图书ID不能为空")
    private Long bookId;

    @NotNull(message = "借阅日期不能为空")
    private LocalDateTime borrowDate;

    @NotNull(message = "应还日期不能为空")
    private LocalDateTime dueDate;

    private LocalDateTime returnDate;

    @Min(value = 0, message = "续借次数不能为负数")
    private Integer renewTimes = 0;

    private Status status = Status.PENDING;

    @DecimalMin(value = "0.00", message = "罚金金额不能为负数")
    private BigDecimal fineAmount = BigDecimal.ZERO;

    private Boolean finePaid = false;

    private String notes;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedTime;

    @TableLogic
    @TableField(fill = FieldFill.INSERT)
    private Boolean deleted = false;

    // 非数据库字段
    @TableField(exist = false)
    @JsonProperty("userName")
    private String userName;

    @TableField(exist = false)
    @JsonProperty("userRealName")
    private String userRealName;

    @TableField(exist = false)
    @JsonProperty("bookTitle")
    private String bookTitle;

    @TableField(exist = false)
    @JsonProperty("bookAuthor")
    private String bookAuthor;

    @TableField(exist = false)
    @JsonProperty("bookIsbn")
    private String bookIsbn;

    @TableField(exist = false)
    @JsonProperty("book")
    private Book book;  // 完整的图书对象

    /**
     * 借阅状态枚举
     */
    public enum Status {
        PENDING("待审批"),
        BORROWED("借阅中"),
        RETURNED("已归还"),
        OVERDUE("已逾期"),
        REJECTED("已拒绝"),
        LOST("丢失");

        private final String description;

        Status(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    // ==================== 业务方法 ====================

    /**
     * 是否已逾期
     */
    public boolean isOverdue() {
        return Status.BORROWED.equals(this.status) && 
               LocalDateTime.now().isAfter(this.dueDate);
    }

    /**
     * 是否可以续借
     */
    public boolean canRenew(int maxRenewTimes) {
        return Status.BORROWED.equals(this.status) && 
               this.renewTimes < maxRenewTimes && 
               !isOverdue();
    }

    /**
     * 是否可以归还
     */
    public boolean canReturn() {
        return Status.BORROWED.equals(this.status) || 
               Status.OVERDUE.equals(this.status);
    }

    /**
     * 获取借阅天数
     */
    public long getBorrowDays() {
        LocalDateTime endTime = returnDate != null ? returnDate : LocalDateTime.now();
        return ChronoUnit.DAYS.between(borrowDate, endTime);
    }

    /**
     * 获取逾期天数
     */
    public long getOverdueDays() {
        if (!isOverdue() && returnDate == null) {
            return 0;
        }
        
        LocalDateTime endTime = returnDate != null ? returnDate : LocalDateTime.now();
        return ChronoUnit.DAYS.between(dueDate, endTime);
    }

    /**
     * 计算罚金
     */
    public BigDecimal calculateFine(BigDecimal finePerDay) {
        long overdueDays = getOverdueDays();
        if (overdueDays <= 0) {
            return BigDecimal.ZERO;
        }
        return finePerDay.multiply(BigDecimal.valueOf(overdueDays));
    }

    /**
     * 获取状态描述
     */
    public String getStatusDescription() {
        return status != null ? status.getDescription() : "";
    }

    /**
     * 获取剩余天数
     */
    public long getRemainingDays() {
        if (returnDate != null) {
            return 0;
        }
        return ChronoUnit.DAYS.between(LocalDateTime.now(), dueDate);
    }
}
