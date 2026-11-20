package com.jarod.agentworkroom.repository;

import com.jarod.agentworkroom.model.Tools;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ToolsRepository extends JpaRepository<Tools, Long> {
}
