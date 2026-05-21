package com.ccp.WorkBridge.message.repo;

import com.ccp.WorkBridge.message.Message;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;


import java.awt.print.Pageable;
import java.nio.channels.FileChannel;

public interface MessageRepository extends JpaRepository<Message, Long> {


    FileChannel findByOrder_IdOrderByCreatedAtDesc(Long orderId);

    Page<Message> findAllByOrder_IdOrderByCreatedAtDesc(Long orderId,org.springframework.data.domain.Pageable pageable);
}
