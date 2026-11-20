package com.jarod.agentworkroom.repository;

import com.jarod.agentworkroom.model.WorkroomSkill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WorkroomSkillRepository extends JpaRepository<WorkroomSkill, Long> {

    /**
     * 根据工作室ID查询所有关联的技能
     */
    List<WorkroomSkill> findByWorkroomId(Long workroomId);
}
