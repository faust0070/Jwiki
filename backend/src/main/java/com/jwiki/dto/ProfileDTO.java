package com.jwiki.dto;

import lombok.Data;

@Data
public class ProfileDTO {
    private String nickname;
    private String email;
    private String avatar;
    private String oldPassword;
    private String newPassword;
}
