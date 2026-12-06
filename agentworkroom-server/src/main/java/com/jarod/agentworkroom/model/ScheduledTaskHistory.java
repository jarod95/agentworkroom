package com.jarod.agentworkroom.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.Data;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;

import jakarta.persistence.Column;

/** 定时任务执行历史 */
@Entity
@Table(name = "system_scheduled_task_history",
	indexes = {
		@Index(name="scheduledtaskhistory_taskid_index",columnList="task_id"),
		@Index(name="scheduledtaskhistory_workchatid_index",columnList="work_chat_id")
	}
)
@Data
public class ScheduledTaskHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 定时任务ID */
    @Column(name = "task_id", nullable = false)
    private Long taskId;

    /** 执行产生的工作聊天ID（可点击进入对话模式继续） */
    @Column(name = "work_chat_id")
    private Long workChatId;

    /**
     * 执行状态
     *
     * RUNNING（执行中）、SUCCESS（成功）、FAILED（失败）
     */
    @Column(nullable = false, length = 30)
    private String status;

    /** 错误信息 */
    @Column(length = 2000)
    private String errorMsg;

    /** 开始时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Column(name = "started_at", nullable = false)
    private LocalDateTime startedAt;

    /** 结束时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Column(name = "finished_at")
    private LocalDateTime finishedAt;
}