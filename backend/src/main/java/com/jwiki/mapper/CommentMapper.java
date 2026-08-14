package com.jwiki.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jwiki.entity.Comment;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface CommentMapper extends BaseMapper<Comment> {

    @Select("SELECT c.*, u.nickname as user_name, u.avatar as user_avatar " +
            "FROM wiki_comment c " +
            "LEFT JOIN wiki_user u ON c.user_id = u.id " +
            "WHERE c.article_id = #{articleId} AND c.is_delete = 0 " +
            "ORDER BY c.create_time ASC")
    List<Comment> selectByArticleId(@Param("articleId") Long articleId);
}
