package com.library.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.library.entity.BookCategory;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

/**
 * 图书分类数据访问层
 * 
 * @author Library Management System
 * @since 2025-01-18
 */
@Mapper
public interface BookCategoryMapper extends BaseMapper<BookCategory> {

    /**
     * 根据编码查找分类
     */
    @Select("SELECT * FROM book_category WHERE code = #{code} AND deleted = 0")
    BookCategory findByCode(@Param("code") String code);

    /**
     * 根据名称查找分类
     */
    @Select("SELECT * FROM book_category WHERE name = #{name} AND deleted = 0")
    BookCategory findByName(@Param("name") String name);

    /**
     * 获取树形分类列表
     */
    @Select("SELECT bc.*, " +
            "(SELECT COUNT(*) FROM book b WHERE b.category_id = bc.id AND b.deleted = 0) as book_count, " +
            "(SELECT name FROM book_category WHERE id = bc.parent_id) as parent_name " +
            "FROM book_category bc " +
            "WHERE bc.deleted = 0 " +
            "ORDER BY bc.level, bc.sort, bc.id")
    List<BookCategory> selectTreeList();

    /**
     * 根据父ID获取子分类
     */
    @Select("SELECT bc.*, " +
            "(SELECT COUNT(*) FROM book b WHERE b.category_id = bc.id AND b.deleted = 0) as book_count " +
            "FROM book_category bc " +
            "WHERE bc.parent_id = #{parentId} AND bc.deleted = 0 " +
            "ORDER BY bc.sort, bc.id")
    List<BookCategory> selectByParentId(@Param("parentId") Long parentId);

    /**
     * 获取顶级分类
     */
    @Select("SELECT bc.*, " +
            "(SELECT COUNT(*) FROM book b WHERE b.category_id = bc.id AND b.deleted = 0) as book_count " +
            "FROM book_category bc " +
            "WHERE bc.parent_id = 0 AND bc.deleted = 0 " +
            "ORDER BY bc.sort, bc.id")
    List<BookCategory> selectTopLevel();

    /**
     * 检查是否有子分类
     */
    @Select("SELECT COUNT(*) FROM book_category WHERE parent_id = #{categoryId} AND deleted = 0")
    int countChildren(@Param("categoryId") Long categoryId);

    /**
     * 检查分类下是否有图书
     */
    @Select("SELECT COUNT(*) FROM book WHERE category_id = #{categoryId} AND deleted = 0")
    int countBooks(@Param("categoryId") Long categoryId);

    /**
     * 获取分类统计信息
     */
    @Select("SELECT " +
            "bc.id, bc.name, bc.code, bc.level, " +
            "COUNT(b.id) as book_count, " +
            "SUM(CASE WHEN b.status = 1 THEN 1 ELSE 0 END) as normal_book_count, " +
            "SUM(CASE WHEN b.available_quantity > 0 THEN 1 ELSE 0 END) as available_book_count " +
            "FROM book_category bc " +
            "LEFT JOIN book b ON bc.id = b.category_id AND b.deleted = 0 " +
            "WHERE bc.deleted = 0 " +
            "GROUP BY bc.id, bc.name, bc.code, bc.level " +
            "ORDER BY bc.level, bc.sort")
    List<Map<String, Object>> getCategoryStatistics();

    /**
     * 批量更新排序
     */
    @Update("<script>" +
            "<foreach collection='categories' item='category' separator=';'>" +
            "UPDATE book_category SET sort = #{category.sort} WHERE id = #{category.id}" +
            "</foreach>" +
            "</script>")
    void batchUpdateSort(@Param("categories") List<BookCategory> categories);

    /**
     * 更新分类层级
     */
    @Update("UPDATE book_category SET level = #{level}, parent_id = #{parentId} WHERE id = #{id}")
    int updateLevelAndParent(@Param("id") Long id, @Param("level") Integer level, @Param("parentId") Long parentId);

    /**
     * 递归获取所有子分类ID
     */
    @Select("<script>" +
            "WITH RECURSIVE category_tree AS (" +
            "  SELECT id, parent_id, level FROM book_category WHERE id = #{categoryId} AND deleted = 0" +
            "  UNION ALL" +
            "  SELECT bc.id, bc.parent_id, bc.level FROM book_category bc" +
            "  INNER JOIN category_tree ct ON bc.parent_id = ct.id" +
            "  WHERE bc.deleted = 0" +
            ")" +
            "SELECT id FROM category_tree WHERE id != #{categoryId}" +
            "</script>")
    List<Long> selectAllChildrenIds(@Param("categoryId") Long categoryId);
}
