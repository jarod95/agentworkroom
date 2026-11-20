package com.jarod.agentworkroom.repository;

import com.jarod.agentworkroom.model.AgentChat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AgentChatRepository extends JpaRepository<AgentChat, Long> {
}
