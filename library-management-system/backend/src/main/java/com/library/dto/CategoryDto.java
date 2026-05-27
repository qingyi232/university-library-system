package com.library.dto;

import lombok.Data;
import javax.validation.constraints.*;

import java.util.List;

/**
 * 图书分类DTO
 * 
 * @author Library Management System
 * @since 2025-01-18
 */
@Data
public class CategoryDto {

    private Long id;

    @NotBlank(message = "分类名称不能为空")
    @Size(min = 2, max = 100, message = "分类名称长度在2-100个字符")
    private String name;

    @NotBlank(message = "分类编码不能为空")
    @Size(min = 1, max = 20, message = "分类编码长度在1-20个字符")
    @Pattern(regexp = "^[A-Z0-9]+$", message = "分类编码只能包含大写字母和数字")
    private String code;

    private Long parentId = 0L;

    @Min(value = 1, message = "分类层级不能小于1")
    @Max(value = 5, message = "分类层级不能大于5")
    private Integer level = 1;

    @Min(value = 0, message = "排序不能小于0")
    private Integer sort = 0;

    @Size(max = 500, message = "分类描述长度不能超过500个字符")
    private String description;

    // 非表单字段，仅用于响应
    private List<CategoryDto> children;
    private String parentName;
    private Integer bookCount;
    private String fullPath;
    private Boolean canDelete;

    /**
     * 是否为顶级分类
     */
    public boolean isTopLevel() {
        return parentId == null || parentId.equals(0L);
    }
}
