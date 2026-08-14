package com.jwiki.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class EditorApplicationDTO {
    @NotBlank(message = "Reason is required")
    private String reason;
}
