package com.library.dto;

import lombok.Data;
import javax.validation.constraints.*;

import java.time.LocalDateTime;

/**
 * 预约请求DTO
 * 
 * @author Library Management System
 * @since 2025-01-19
 */
@Data
public class ReservationRequest {

    @NotNull(message = "用户ID不能为空")
    private Long userId;

    @NotNull(message = "图书ID不能为空")
    private Long bookId;

    /**
     * 预约到期天数（可选，默认使用系统配置）
     */
    @Min(value = 1, message = "预约天数必须大于0")
    @Max(value = 7, message = "预约天数不能超过7天")
    private Integer reservationDays;

    /**
     * 预约到期时间（可选）
     */
    private LocalDateTime expireTime;

    /**
     * 预约备注
     */
    @Size(max = 500, message = "备注长度不能超过500个字符")
    private String notes;
}
