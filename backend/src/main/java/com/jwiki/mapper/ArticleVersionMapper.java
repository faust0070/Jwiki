package com.jwiki.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jwiki.entity.ArticleVersion;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface ArticleVersionMapper extends BaseMapper<ArticleVersion> {

    @Select("SELECT v.*, u.nickname as editor_name FROM wiki_article_version v " +
            "LEFT JOIN wiki_user u ON v.editor_id = u.id " +
            "WHERE v.article_id = #{articleId} AND v.is_delete = 0 " +
            "ORDER BY v.version_no DESC")
    List<ArticleVersion> selectByArticleId(@Param("articleId") Long articleId);
}
