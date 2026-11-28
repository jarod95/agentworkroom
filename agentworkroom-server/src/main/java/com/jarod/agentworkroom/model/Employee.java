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
    @Column(nullable = false, unique=true, length = 50)
    private String name;
    
    /** 职务 */
    @Column(nullable = false, length = 50)
    private String position‌;
    
    /** 简介 3行文本框*/
    @Column(nullable = false, length = 200)
    private String descript;

    /** 
     * 模型ID
     * 选择框，选项从LlmModelController findAll读取
     *  */
    @Column(name = "llm_model_id", nullable = false)
    private Long llmModelId;
    
    /** 职责（提示词） 使用Markdown编辑器 */
    @Lob
    @Column(nullable = false)
    private String prompt;
    
}