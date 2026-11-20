package com.jarod.agentworkroom.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import jakarta.persistence.Column;

/** 工作室知识库 */
@Entity
@Table(name = "system_workroom_knowledge")
@Data
public class WorkroomKnowledge {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 工作室ID */
    @Column(name = "workroom_id", nullable = false)
    private Long workroomId;
    
    /** 知识库ID */
    @Column(name = "knowledge_id", nullable = false)
    private Long knowledgeId;
    
}