package com.library.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 图书实体类
 * 
 * @author Library Management System
 * @since 2025-01-17
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("book")
public class Book {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String isbn;

    @NotBlank(message = "书名不能为空")
    private String title;

    private String subtitle;

    @NotBlank(message = "作者不能为空")
    private String author;

    private String translator;

    @NotBlank(message = "出版社不能为空")
    private String publisher;

    private LocalDate publishDate;

    private Integer pages;

    @DecimalMin(value = "0.0", message = "价格不能为负数")
    private BigDecimal price;

    private String binding;

    private String language = "中文";

    @NotNull(message = "图书分类不能为空")
    private Long categoryId;

    private String callNumber;

    private String location;

    @Min(value = 1, message = "总数量不能小于1")
    private Integer totalQuantity = 1;

    @Min(value = 0, message = "可借数量不能小于0")
    private Integer availableQuantity = 1;

    @Min(value = 0, message = "已借数量不能小于0")
    private Integer borrowedQuantity = 0;

    @Min(value = 0, message = "预约数量不能小于0")
    private Integer reservedQuantity = 0;

    private String coverUrl;

    private String summary;

    private String keywords;

    private Status status = Status.NORMAL;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedTime;

    @TableLogic
    @TableField(fill = FieldFill.INSERT)
    private Boolean deleted = false;

    /**
     * 图书状态枚举
     */
    public enum Status {
        OFFLINE(0, "下架"),
        NORMAL(1, "正常"),
        MAINTENANCE(2, "维护中");

        @EnumValue  // 标记数据库存储的值
        private final int code;
        private final String description;

        Status(int code, String description) {
            this.code = code;
            this.description = description;
        }

        public int getCode() {
            return code;
        }

        public String getDescription() {
            return description;
        }
    }

    // ==================== 业务方法 ====================

    /**
     * 是否可借阅
     */
    public boolean isAvailableForBorrow() {
        return Status.NORMAL.equals(this.status) && 
               this.availableQuantity > 0 && 
               !this.deleted;
    }

    /**
     * 是否可预约
     */
    public boolean isAvailableForReservation() {
        return Status.NORMAL.equals(this.status) && 
               this.availableQuantity == 0 && 
               !this.deleted;
    }

    /**
     * 获取状态描述
     */
    public String getStatusDescription() {
        return status != null ? status.getDescription() : "";
    }

    /**
     * 获取借阅率
     */
    public double getBorrowRate() {
        if (totalQuantity == null || totalQuantity == 0) {
            return 0.0;
        }
        return (double) borrowedQuantity / totalQuantity * 100;
    }

    /**
     * 获取可借比率
     */
    public double getAvailableRate() {
        if (totalQuantity == null || totalQuantity == 0) {
            return 0.0;
        }
        return (double) availableQuantity / totalQuantity * 100;
    }
}
