package com.library.dto;

import com.library.entity.Book;
import lombok.Data;
import javax.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 图书DTO
 * 
 * @author Library Management System
 * @since 2025-01-18
 */
@Data
public class BookDto {

    private Long id;

    @Pattern(regexp = "^(97[89])?\\d{9}[\\dX]$", message = "ISBN格式不正确")
    private String isbn;

    @NotBlank(message = "书名不能为空")
    @Size(max = 255, message = "书名长度不能超过255个字符")
    private String title;

    @Size(max = 255, message = "副标题长度不能超过255个字符")
    private String subtitle;

    @NotBlank(message = "作者不能为空")
    @Size(max = 255, message = "作者长度不能超过255个字符")
    private String author;

    @Size(max = 255, message = "译者长度不能超过255个字符")
    private String translator;

    @NotBlank(message = "出版社不能为空")
    @Size(max = 100, message = "出版社长度不能超过100个字符")
    private String publisher;

    private LocalDate publishDate;

    @Min(value = 1, message = "页数必须大于0")
    private Integer pages;

    @DecimalMin(value = "0.0", message = "价格不能为负数")
    private BigDecimal price;

    @Size(max = 20, message = "装帧描述长度不能超过20个字符")
    private String binding;

    @Size(max = 20, message = "语言长度不能超过20个字符")
    private String language = "中文";

    @NotNull(message = "图书分类不能为空")
    private Long categoryId;

    @Size(max = 50, message = "索书号长度不能超过50个字符")
    private String callNumber;

    @Size(max = 100, message = "馆藏位置长度不能超过100个字符")
    private String location;

    @Min(value = 1, message = "总数量必须大于0")
    @NotNull(message = "总数量不能为空")
    private Integer totalQuantity;

    @Size(max = 255, message = "封面URL长度不能超过255个字符")
    private String coverUrl;

    @Size(max = 2000, message = "内容简介长度不能超过2000个字符")
    private String summary;

    @Size(max = 255, message = "关键词长度不能超过255个字符")
    private String keywords;

    private Book.Status status = Book.Status.NORMAL;

    // 非表单字段，仅用于响应
    private Integer availableQuantity;
    private Integer borrowedQuantity;
    private Integer reservedQuantity;
    private String categoryName;
    private String statusDescription;
    private Double borrowRate;
    private Double availableRate;
}
