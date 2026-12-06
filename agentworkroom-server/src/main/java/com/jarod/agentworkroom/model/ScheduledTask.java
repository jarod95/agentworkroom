package com.jarod.agentworkroom.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import lombok.Data;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;

import jakarta.persistence.Column;

/** 定时任务 */
@Entity
@Table(name = "system_scheduled_task",
	indexes = {
		@Index(name="scheduledtask_workroomid_index",columnList="workroom_id")
	}
)
@Data
public class ScheduledTask {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 名称 */
    @Column(nullable = false, length = 100)
    private String name;

    /** 工作室ID */
    @Column(name = "workroom_id", nullable = false)
    private Long workroomId;

    /** 任务内容 */
    @Lob
    @Column(name = "task_content", nullable = false)
    private String taskContent;

    /**
     * 时间类型
     *
     * CRON（表达式）、INTERVAL（固定间隔）、ONE_TIME（一次性）
     */
    @Column(name = "time_type", nullable = false, length = 30)
    private String timeType;

    /**
     * 时间设定
     *
     * CRON：cron表达式，如 0 0 9 * * ?
     * INTERVAL：间隔秒数，如 3600
     * ONE_TIME：执行时间，格式 yyyy-MM-dd HH:mm:ss
     */
    @Lob
    @Column(name = "time_config", nullable = false)
    private String timeConfig;

    /** 是否启用 */
    @Column(name = "enabled", nullable = false)
    private boolean enabled;

    /** 上次执行时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Column(name = "last_exec_at")
    private LocalDateTime lastExecAt;

    /** 下次执行时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Column(name = "next_exec_at")
    private LocalDateTime nextExecAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}