package com.jarod.agentworkroom.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import lombok.Data;

import java.time.LocalDateTime;

import jakarta.persistence.Column;

/** 智能体聊天 */
@Entity
@Table(name = "system_agent_chat")
@Data
public class AgentChat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 名称 */
    @Column(nullable = false, length = 100)
    private String name;
    
    /** 模型ID */
    @Column(name = "llm_model_id", nullable = false)
    private Long llmModelId;

    /** 角色（提示词） 使用Markdown编辑器 */
    @Lob
    @Column(nullable = false)
    private String prompt;
    
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}