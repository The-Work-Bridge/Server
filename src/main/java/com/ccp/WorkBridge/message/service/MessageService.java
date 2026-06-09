package com.ccp.WorkBridge.message.service;

import com.ccp.WorkBridge.file.FileEntity;
import com.ccp.WorkBridge.file.repo.FileRepository;
import com.ccp.WorkBridge.message.Message;
import com.ccp.WorkBridge.message.MessageFile;
import com.ccp.WorkBridge.message.dto.MessageResponse;
import com.ccp.WorkBridge.message.dto.SendMessageRequest;
import com.ccp.WorkBridge.message.mapper.MessageMapper;
import com.ccp.WorkBridge.message.repo.MessageFileRepository;
import com.ccp.WorkBridge.message.repo.MessageRepository;
import com.ccp.WorkBridge.order.Order;
import com.ccp.WorkBridge.order.repo.OrderRepository;
import com.ccp.WorkBridge.user.User;
import com.ccp.WorkBridge.user.repo.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MessageService {
    private final MessageRepository messageRepository;
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final FileRepository fileRepository;
    private final MessageMapper messageMapper;
    private final MessageFileRepository messageFileRepository;

    @Transactional
    public MessageResponse createMessage(Long orderId, Long senderId , SendMessageRequest request) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        User sender = userRepository.findById(senderId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Message message = messageRepository.save(Message.builder()
                .order(order)
                .sender(sender)
                .content(request.content())
                .build());

        if(request.fileIds() != null && !request.fileIds().isEmpty()) {
            List<FileEntity> files = fileRepository.findAllById(request.fileIds());

            List<MessageFile> messageFiles = files.stream()
                    .map(file -> {
                        MessageFile mf = new MessageFile();
                        mf.setMessage(message);
                        mf.setFile(file);
                        return mf;
                    }).toList();
            messageFiles = messageFileRepository.saveAll(messageFiles);
            message.setFiles(messageFiles);
        }

        return messageMapper.toDto(message);
    }

    public Page<MessageResponse> getOrderMessages(
            Long orderId,
            Pageable pageable
    ) {

        return messageRepository
                .findAllByOrder_IdOrderByCreatedAtDesc(orderId, pageable)
                .map(messageMapper::toDto);
    }
}