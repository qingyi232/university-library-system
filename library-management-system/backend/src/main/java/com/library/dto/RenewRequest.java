package com.library.dto;

import lombok.Data;
import javax.validation.constraints.*;

import java.util.List;

/**
 * 续借请求DTO
 * 
 * @author Library Management System
 * @since 2025-01-19
 */
@Data
public class RenewRequest {

    @NotEmpty(message = "借阅记录ID列表不能为空")
    private List<Long> borrowRecordIds;

    /**
     * 续借天数（可选，默认使用系统配置）
     */
    @Min(value = 1, message = "续借天数必须大于0")
    @Max(value = 30, message = "续借天数不能超过30天")
    private Integer renewDays;

    /**
     * 续借备注
     */
    @Size(max = 500, message = "备注长度不能超过500个字符")
    private String notes;
}
