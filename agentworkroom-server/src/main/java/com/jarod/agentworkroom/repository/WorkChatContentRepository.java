package com.jarod.agentworkroom.repository;

import com.jarod.agentworkroom.model.WorkChatContent;

import jakarta.transaction.Transactional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface WorkChatContentRepository extends JpaRepository<WorkChatContent, Long> {

    /**
     * 根据工作聊天ID查询所有聊天内容
     */
    List<WorkChatContent> findByWorkChatId(Long workChatId);

    /**
     * 根据回复的工作聊天内容ID查询聊天内容
     */
    List<WorkChatContent> findByAnswerWorkChatContentId(Long answerWorkChatContentId);
    
    @Modifying(clearAutomatically = true)
    @Transactional(rollbackOn=Throwable.class)
    @Query(value = "update SYSTEM_WORK_CHAT_CONTENT set APPROVE_RESULT=:approveResult, APPROVE_At=:approveAt where id=:id", nativeQuery = true)
    void updateApproveById(Long id, boolean approveResult, LocalDateTime approveAt);
}
