package com.jarod.agentworkroom.repository;

import com.jarod.agentworkroom.model.ScheduledTask;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ScheduledTaskRepository extends JpaRepository<ScheduledTask, Long> {

    /**
     * 查询所有定时任务（按ID倒序）
     */
    List<ScheduledTask> findAllByOrderByIdDesc();

    /**
     * 查询所有启用的定时任务
     */
    List<ScheduledTask> findByEnabledTrue();

    /**
     * 根据工作室ID查询定时任务
     */
    List<ScheduledTask> findByWorkroomId(Long workroomId);
}