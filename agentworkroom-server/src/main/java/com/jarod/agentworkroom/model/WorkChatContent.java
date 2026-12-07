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

import jakarta.persistence.Column;

/** 工作聊天内容 */
@Entity
@Table(name = "system_work_chat_content",
	indexes = {
		@Index(name="workchatcontent_agentchatid_index",columnList="work_chat_id"),
		@Index(name="workchatcontent_taskid_index",columnList="task_id"),
		@Index(name="workchatcontent_answerworkchatcontentid_index",columnList="answer_work_chat_content_id")
	}
)
@Data
public class WorkChatContent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 工作室聊天ID */
    @Column(name = "work_chat_id", nullable = false)
    private Long workChatId;
    
    /** 名称 */
    @Column(nullable = false, length = 60)
    private String role;
    
    /** 用户ID */
    @Column(name = "user_id", nullable = false, length = 60)
    private String userId;
    
    /** 内容 */
    @Lob
    @Column
    private String content;
    
    /** 文本 */
    @Lob
    @Column(name="text_content", nullable = false)
    private String textContent;

    /** 任务标识 */
    @Column(name = "task_id", nullable = false, length = 60)
    private String taskId;
    
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    /** 智能体聊天回复ID */
    @Column(name = "answer_work_chat_content_id")
    private Long answerWorkChatContentId;
    
    /** 是否需要确认 */
    @Column(name = "approve_need")
    private Boolean approveNeed;
    
    /** 确认结果 */
    @Column(name = "approve_result")
    private Boolean approveResult;
    /** 确认时间 */
    @Column(name = "approve_at")
    private LocalDateTime approveAt;
    

    /** channel聊天ID */
    @Column(name = "channel_provider_id")
    private Long channelProviderId;
}