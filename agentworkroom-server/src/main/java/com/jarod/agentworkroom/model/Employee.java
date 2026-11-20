package com.jarod.agentworkroom.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import lombok.Data;
import jakarta.persistence.Column;

/** 员工 */
@Entity
@Table(name = "system_employee")
@Data
public class Employee‌ {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 名称 */
    @Column(nullable = false, unique=true, length = 100)
    private String name;
    
    /** 职务 */
    @Column(nullable = false, unique=true, length = 100)
    private String position‌;
    
    /** 简介 */
    @Column(nullable = false, length = 500)
    private String descript;

    /** 大模型ID */
    @Column(name = "llm_model_id", nullable = false)
    private Long llmModelId;
    
    /** 职责（提示词） */
    @Lob
    @Column(nullable = false)
    private String prompt;
    
}