package com.jwiki.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jwiki.entity.Attachment;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface AttachmentMapper extends BaseMapper<Attachment> {

    @Select("SELECT a.*, u.nickname as uploader_name FROM wiki_attachment a " +
            "LEFT JOIN wiki_user u ON a.uploader_id = u.id " +
            "WHERE a.article_id = #{articleId} AND a.is_delete = 0 " +
            "ORDER BY a.create_time DESC")
    List<Attachment> selectByArticleId(@Param("articleId") Long articleId);
}
