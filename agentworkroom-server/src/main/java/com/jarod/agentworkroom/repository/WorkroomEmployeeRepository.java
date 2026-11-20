package com.jarod.agentworkroom.repository;

import com.jarod.agentworkroom.model.WorkroomEmployee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WorkroomEmployeeRepository extends JpaRepository<WorkroomEmployee, Long> {

    /**
     * 根据工作室ID查询所有关联的员工
     */
    List<WorkroomEmployee> findByWorkroomId(Long workroomId);
}
