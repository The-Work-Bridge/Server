package com.ccp.WorkBridge.message.mapper;

import com.ccp.WorkBridge.file.dto.FileDto;
import com.ccp.WorkBridge.file.service.FileStorageService;
import com.ccp.WorkBridge.message.Message;
import com.ccp.WorkBridge.message.dto.MessageResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class MessageMapper {

    private final FileStorageService storageService;

    public MessageResponse toDto(Message message) {
        List<FileDto> files = Optional.ofNullable(message.getFiles())
                .orElse(Collections.emptyList())
                .stream()
                .map(mf -> new FileDto(
                        mf.getFile().getId(),
                        storageService.generateDownloadUrl(mf.getFile().getStorageKey()),
                        mf.getFile().getStorageKey(),
                        mf.getFile().getSizeBytes(),
                        mf.getFile().getOriginalName(),
                        mf.getFile().getMimeType()
                ))
                .toList();

        return new MessageResponse(
                message.getId(),
                message.getOrder().getId(),
                message.getSender().getFullName(),
                message.getContent(),
                files,
                message.getCreatedAt()
        );
    }
}