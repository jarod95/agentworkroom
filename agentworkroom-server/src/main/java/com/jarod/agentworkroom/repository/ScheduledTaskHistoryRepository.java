package com.jarod.agentworkroom.repository;

import com.jarod.agentworkroom.model.ScheduledTaskHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ScheduledTaskHistoryRepository extends JpaRepository<ScheduledTaskHistory, Long> {

    /**
     * 根据定时任务ID查询执行历史（按ID倒序）
     */
    List<ScheduledTaskHistory> findByTaskIdOrderByIdDesc(Long taskId);

    /**
     * 查询所有执行历史（按ID倒序）
     */
    List<ScheduledTaskHistory> findAllByOrderByIdDesc();
}