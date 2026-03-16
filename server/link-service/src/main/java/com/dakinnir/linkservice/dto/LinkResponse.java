package com.dakinnir.linkservice.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class LinkResponse {
    private String shortCode;
    private String originalUrl;
    private String shortUrl;
    private Long clickCount;
}