package com.ccp.WorkBridge.message.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record SendMessageRequest(
        @JsonProperty("content")
        String content,
        List<Long> fileIds
) {}
