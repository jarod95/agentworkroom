package com.jarod.agentworkroom.repository;

import com.jarod.agentworkroom.model.AgentChatContent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AgentChatContentRepository extends JpaRepository<AgentChatContent, Long> {

    /**
     * 根据智能体聊天ID查询所有聊天内容
     */
    List<AgentChatContent> findAllByAgentChatId(Long agentChatId);
    AgentChatContent findByAnswerAgentChatContentId(Long answerAgentChatContentId);
}
