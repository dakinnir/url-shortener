package com.dakinnir.linkservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class CreateLinkRequest {

    @NotBlank(message = "Original URL cannot be blank")
    @Pattern(regexp = "^(https?://).+", message = "Original URL must start with http:// or https://")
    private String originalUrl;
}

