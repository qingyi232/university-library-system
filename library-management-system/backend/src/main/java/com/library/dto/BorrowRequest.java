package com.library.dto;

import lombok.Data;
import javax.validation.constraints.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 借阅请求DTO
 * 
 * @author Library Management System
 * @since 2025-01-19
 */
@Data
public class BorrowRequest {

    @NotNull(message = "用户ID不能为空")
    private Long userId;

    @NotEmpty(message = "图书ID列表不能为空")
    private List<Long> bookIds;

    /**
     * 借阅天数（可选，默认使用系统配置）
     */
    @Min(value = 1, message = "借阅天数必须大于0")
    @Max(value = 90, message = "借阅天数不能超过90天")
    private Integer borrowDays;

    /**
     * 预计归还日期（可选）
     */
    private LocalDateTime expectedReturnDate;

    /**
     * 备注
     */
    @Size(max = 500, message = "备注长度不能超过500个字符")
    private String notes;

    /**
     * 是否来自预约
     */
    private Boolean fromReservation = false;

    /**
     * 预约记录ID（如果来自预约）
     */
    private Long reservationId;
}
