package com.jwiki.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

@Data
public class ChangePasswordDTO {

    @NotBlank(message = "old password required")
    private String oldPassword;

    @NotBlank(message = "new password required")
    @Size(min = 6, max = 72, message = "password must be 6-72 characters")
    private String newPassword;
}
