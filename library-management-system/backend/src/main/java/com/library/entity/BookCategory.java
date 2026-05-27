package com.library.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 图书分类实体类
 * 
 * @author Library Management System
 * @since 2025-01-17
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("book_category")
public class BookCategory {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @NotBlank(message = "分类名称不能为空")
    private String name;

    @NotBlank(message = "分类编码不能为空")
    private String code;

    private Long parentId = 0L;

    @Min(value = 1, message = "分类层级不能小于1")
    @Max(value = 5, message = "分类层级不能大于5")
    private Integer level = 1;

    private Integer sort = 0;

    private String description;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedTime;

    @TableLogic
    @TableField(fill = FieldFill.INSERT)
    private Boolean deleted = false;

    // 非数据库字段
    @TableField(exist = false)
    private List<BookCategory> children;

    @TableField(exist = false)
    private String parentName;

    @TableField(exist = false)
    private Integer bookCount;

    // ==================== 业务方法 ====================

    /**
     * 是否为顶级分类
     */
    public boolean isTopLevel() {
        return parentId == null || parentId.equals(0L);
    }

    /**
     * 获取完整分类路径
     */
    public String getFullPath() {
        return code + " - " + name;
    }

    /**
     * 是否可以删除
     */
    public boolean canDelete() {
        return bookCount == null || bookCount == 0;
    }
}
