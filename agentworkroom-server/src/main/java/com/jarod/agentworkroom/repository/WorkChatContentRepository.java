package com.jarod.agentworkroom.repository;

import com.jarod.agentworkroom.model.WorkChatContent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WorkChatContentRepository extends JpaRepository<WorkChatContent, Long> {

    /**
     * 根据工作聊天ID查询所有聊天内容
     */
    List<WorkChatContent> findByWorkChatId(Long workChatId);
}
