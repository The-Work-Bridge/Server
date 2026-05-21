package com.ccp.WorkBridge.message.dto;

import com.ccp.WorkBridge.file.dto.FileDto;
import com.ccp.WorkBridge.message.Message;
import java.time.Instant;
import java.util.List;

public record MessageResponse(
        Long id,
        Long orderId,
        String authorName,
        String content,
        List<FileDto> files,
        Instant createdAt
) {


}
