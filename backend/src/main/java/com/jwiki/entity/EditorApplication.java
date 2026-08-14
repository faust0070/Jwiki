package com.jwiki.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("wiki_editor_application")
public class EditorApplication {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String reason;
    private String status;
    private Long reviewerId;
    private String reviewComment;

    @TableLogic
    private Integer isDelete;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableField(exist = false)
    private String userName;
    @TableField(exist = false)
    private String userNickname;
    @TableField(exist = false)
    private String reviewerName;
}
