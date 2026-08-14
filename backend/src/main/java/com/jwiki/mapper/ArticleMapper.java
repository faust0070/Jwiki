package com.jwiki.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jwiki.entity.Article;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface ArticleMapper extends BaseMapper<Article> {

    @Select("<script>" +
            "SELECT a.*, u.nickname as author_name, c.name as category_name " +
            "FROM wiki_article a " +
            "LEFT JOIN wiki_user u ON a.author_id = u.id " +
            "LEFT JOIN wiki_category c ON a.category_id = c.id " +
            "WHERE a.is_delete = 0 " +
            "<if test='categoryId != null'> AND a.category_id = #{categoryId}</if> " +
            "<if test='status != null and status != \"\"'> AND a.status = #{status}</if> " +
            "<if test='keyword != null and keyword != \"\"'> AND (a.title LIKE CONCAT('%',#{keyword},'%') OR a.content LIKE CONCAT('%',#{keyword},'%'))</if> " +
            "ORDER BY a.create_time DESC" +
            "</script>")
    IPage<Article> selectArticlePage(Page<Article> page,
                                     @Param("categoryId") Long categoryId,
                                     @Param("status") String status,
                                     @Param("keyword") String keyword);

    @Select("SELECT a.*, u.nickname as author_name, c.name as category_name " +
            "FROM wiki_article a " +
            "LEFT JOIN wiki_user u ON a.author_id = u.id " +
            "LEFT JOIN wiki_category c ON a.category_id = c.id " +
            "WHERE a.id = #{id} AND a.is_delete = 0")
    Article selectArticleDetail(@Param("id") Long id);
}
