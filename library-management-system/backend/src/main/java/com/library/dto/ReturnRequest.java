package com.library.dto;

import lombok.Data;
import javax.validation.constraints.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 归还请求DTO
 * 
 * @author Library Management System
 * @since 2025-01-19
 */
@Data
public class ReturnRequest {

    @NotEmpty(message = "借阅记录ID列表不能为空")
    private List<Long> borrowRecordIds;

    /**
     * 实际归还时间（默认为当前时间）
     */
    private LocalDateTime returnTime;

    /**
     * 归还备注
     */
    @Size(max = 500, message = "备注长度不能超过500个字符")
    private String notes;

    /**
     * 图书状态（是否有损坏等）
     */
    private String bookCondition;

    /**
     * 是否支付罚金
     */
    private Boolean finePaid = false;
}
