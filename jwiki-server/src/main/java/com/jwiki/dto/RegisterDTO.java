package com.jwiki.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

@Data
public class RegisterDTO {

    @NotBlank(message = "username required")
    @Size(min = 3, max = 32, message = "username must be 3-32 characters")
    private String username;

    @NotBlank(message = "password required")
    @Size(min = 6, max = 72, message = "password must be 6-72 characters")
    private String password;

    private String nickname;

    private String email;
}
