package com.ccp.WorkBridge.message.controller;

import com.ccp.WorkBridge.dto.CustomUserDetails;
import com.ccp.WorkBridge.message.Message;
import com.ccp.WorkBridge.message.mapper.MessageMapper;
import com.ccp.WorkBridge.message.service.MessageService;
import com.ccp.WorkBridge.message.dto.SendMessageRequest;
import com.ccp.WorkBridge.message.dto.MessageResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequiredArgsConstructor
public class ChatController {
    private final MessageService messageService;
    private final SimpMessagingTemplate messagingTemplate;


    @MessageMapping("/chat/order/{orderId}/send")
    public void sendMessage(
            @DestinationVariable Long orderId,
            SendMessageRequest request,
            Authentication authentication
    ) {
        Long userId = (Long) authentication.getPrincipal();

        MessageResponse message = messageService.createMessage(orderId, userId, request);
        messagingTemplate.convertAndSend(
                "/topic/order/" + orderId,
                message
        );
    }

    @GetMapping("/chat/order/{orderId}/messages")
    public Page<MessageResponse> getHistory(
            @PathVariable Long orderId,
            Pageable pageable
    ) {
        return messageService.getOrderMessages(orderId, pageable);
    }
}
