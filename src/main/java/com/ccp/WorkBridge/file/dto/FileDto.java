package com.ccp.WorkBridge.file.dto;

public record FileDto(
        Long id,
        String url,
        String key,
        Long size,
        String originalName,
        String mimeType
) {
}
