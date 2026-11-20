package com.jarod.agentworkroom.repository;

import com.jarod.agentworkroom.model.LlmModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LlmModelRepository extends JpaRepository<LlmModel, Long> {

    /**
     * 根据大模型供应商ID查询所有模型
     */
    List<LlmModel> findByLlmId(Long llmId);
}
