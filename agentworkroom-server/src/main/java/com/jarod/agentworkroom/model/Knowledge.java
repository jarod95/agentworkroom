package com.jarod.agentworkroom.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import lombok.Data;
import jakarta.persistence.Column;

/** 工作室 */
@Entity
@Table(name = "system_knowledge")
@Data
public class Knowledge {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 名称 */
    @Column(nullable = false, unique=true, length = 100)
    private String name;
    
    /** 内容 */
    @Lob
    @Column(nullable = false)
    private String content;
    
    /** 向量模型ID */
    @Column(name = "llm_model_id", nullable = false)
    private Long llmModelId;
}