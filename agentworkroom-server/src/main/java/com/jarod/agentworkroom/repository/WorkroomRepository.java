package com.jarod.agentworkroom.repository;

import com.jarod.agentworkroom.model.Workroom;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WorkroomRepository extends JpaRepository<Workroom, Long> {

    /**
     * 根据工作区ID查询所有工作室
     */
    List<Workroom> findByWorkspaceId(Long workspaceId);
}
