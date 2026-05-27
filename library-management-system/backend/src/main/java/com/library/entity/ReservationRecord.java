package com.library.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.*;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * 预约记录实体类
 * 
 * @author Library Management System
 * @since 2025-01-19
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("reservation_record")
public class ReservationRecord {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @NotNull(message = "用户ID不能为空")
    private Long userId;

    @NotNull(message = "图书ID不能为空")
    private Long bookId;

    @NotNull(message = "预约日期不能为空")
    private LocalDateTime reservationDate;

    @NotNull(message = "预约到期日期不能为空")
    private LocalDateTime expireDate;

    private Status status = Status.ACTIVE;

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
    private String userName;

    @TableField(exist = false)
    private String userRealName;

    @TableField(exist = false)
    private String bookTitle;

    @TableField(exist = false)
    private String bookAuthor;

    @TableField(exist = false)
    private String bookIsbn;

    /**
     * 预约状态枚举
     */
    public enum Status {
        ACTIVE("有效"),
        CANCELLED("已取消"),
        FULFILLED("已履行"),
        EXPIRED("已过期");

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
     * 是否已过期
     */
    public boolean isExpired() {
        return Status.ACTIVE.equals(this.status) && 
               LocalDateTime.now().isAfter(this.expireDate);
    }

    /**
     * 是否可以取消
     */
    public boolean canCancel() {
        return Status.ACTIVE.equals(this.status) && !isExpired();
    }

    /**
     * 是否可以履行（转为借阅）
     */
    public boolean canFulfill() {
        return Status.ACTIVE.equals(this.status) && !isExpired();
    }

    /**
     * 获取预约天数
     */
    public long getReservationDays() {
        LocalDateTime endTime = LocalDateTime.now();
        return ChronoUnit.DAYS.between(reservationDate, endTime);
    }

    /**
     * 获取剩余天数
     */
    public long getRemainingDays() {
        if (!Status.ACTIVE.equals(this.status)) {
            return 0;
        }
        return ChronoUnit.DAYS.between(LocalDateTime.now(), expireDate);
    }

    /**
     * 获取状态描述
     */
    public String getStatusDescription() {
        return status != null ? status.getDescription() : "";
    }
}
