package com.jarod.agentworkroom.repository;

import java.util.List;

import com.jarod.agentworkroom.model.AgentChat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AgentChatRepository extends JpaRepository<AgentChat, Long> {
	public List<AgentChat> findAllByOrderByIdDesc();
	public List<AgentChat> findTop10ByOrderByIdDesc();
}
