package com.jarod.agentworkroom.repository;

import com.jarod.agentworkroom.model.Llm;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LlmRepository extends JpaRepository<Llm, Long> {
}
