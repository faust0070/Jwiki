package com.jwiki.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jwiki.entity.EditorApplication;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface EditorApplicationMapper extends BaseMapper<EditorApplication> {

    @Select("SELECT a.*, u.username as user_name, u.nickname as user_nickname, " +
            "r.nickname as reviewer_name " +
            "FROM wiki_editor_application a " +
            "LEFT JOIN wiki_user u ON a.user_id = u.id " +
            "LEFT JOIN wiki_user r ON a.reviewer_id = r.id " +
            "WHERE a.is_delete = 0 " +
            "ORDER BY a.create_time DESC")
    List<EditorApplication> selectAllWithUser();

    @Select("SELECT a.*, u.username as user_name, u.nickname as user_nickname, " +
            "r.nickname as reviewer_name " +
            "FROM wiki_editor_application a " +
            "LEFT JOIN wiki_user u ON a.user_id = u.id " +
            "LEFT JOIN wiki_user r ON a.reviewer_id = r.id " +
            "WHERE a.user_id = #{userId} AND a.is_delete = 0 " +
            "ORDER BY a.create_time DESC")
    List<EditorApplication> selectByUserId(@Param("userId") Long userId);
}
