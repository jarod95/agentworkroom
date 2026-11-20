package com.jarod.agentworkroom.repository;

import com.jarod.agentworkroom.model.WorkroomKnowledge;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WorkroomKnowledgeRepository extends JpaRepository<WorkroomKnowledge, Long> {

    /**
     * 根据工作室ID查询所有关联的知识库
     */
    List<WorkroomKnowledge> findByWorkroomId(Long workroomId);
}
