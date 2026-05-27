package com.library.dto;

import lombok.Data;
import javax.validation.constraints.Min;

/**
 * 图书搜索请求DTO
 * 
 * @author Library Management System
 * @since 2025-01-18
 */
@Data
public class BookSearchRequest {

    /**
     * 搜索关键词
     */
    private String keyword;

    /**
     * 图书分类ID
     */
    private Long categoryId;

    /**
     * 作者
     */
    private String author;

    /**
     * 出版社
     */
    private String publisher;

    /**
     * ISBN
     */
    private String isbn;

    /**
     * 索书号
     */
    private String callNumber;

    /**
     * 馆藏位置
     */
    private String location;

    /**
     * 图书状态
     */
    private Integer status;

    /**
     * 是否只显示可借图书
     */
    private Boolean availableOnly = false;

    /**
     * 出版年份开始
     */
    private Integer publishYearStart;

    /**
     * 出版年份结束
     */
    private Integer publishYearEnd;

    /**
     * 最小页数
     */
    @Min(value = 1, message = "最小页数必须大于0")
    private Integer minPages;

    /**
     * 最大页数
     */
    @Min(value = 1, message = "最大页数必须大于0")
    private Integer maxPages;

    /**
     * 语言
     */
    private String language;

    /**
     * 排序字段
     */
    private String sortField = "updated_time";

    /**
     * 排序方向
     */
    private String sortOrder = "desc";

    /**
     * 页码
     */
    @Min(value = 1, message = "页码必须大于0")
    private Integer current = 1;

    /**
     * 每页数量
     */
    @Min(value = 1, message = "每页数量必须大于0")
    private Integer size = 10;

    /**
     * 是否高级搜索
     */
    private Boolean advanced = false;

    /**
     * 搜索类型：title-标题，author-作者，isbn-ISBN，all-全部
     */
    private String searchType = "all";

    /**
     * 是否全文搜索
     */
    private Boolean fullText = false;
}
