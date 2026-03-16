package com.dakinnir.linkservice.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateLinkRequest {

    @NotBlank(message = "Original URL cannot be blank")
    private String originalUrl;
}

