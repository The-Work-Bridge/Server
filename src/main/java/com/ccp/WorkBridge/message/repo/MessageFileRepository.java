package com.ccp.WorkBridge.message.repo;

import com.ccp.WorkBridge.message.MessageFile;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MessageFileRepository extends JpaRepository<MessageFile, Long> {
}
