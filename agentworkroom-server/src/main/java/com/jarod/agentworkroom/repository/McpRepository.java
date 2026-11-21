package com.jarod.agentworkroom.repository;

import com.jarod.agentworkroom.model.Mcp;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface McpRepository extends JpaRepository<Mcp, Long> {
}
