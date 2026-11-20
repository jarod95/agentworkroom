package com.jarod.agentworkroom.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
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
    
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}