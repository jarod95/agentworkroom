package com.jarod.agentworkroom.repository;

import com.jarod.agentworkroom.model.WorkroomTools;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WorkroomToolsRepository extends JpaRepository<WorkroomTools, Long> {

    /**
     * 根据工作室ID查询所有关联的工具
     */
    List<WorkroomTools> findByWorkroomId(Long workroomId);
}
