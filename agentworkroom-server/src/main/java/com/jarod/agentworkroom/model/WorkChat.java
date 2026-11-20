package com.jarod.agentworkroom.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

import java.time.LocalDateTime;

import jakarta.persistence.Column;

/** 工作聊天 */
@Entity
@Table(name = "system_work_chat")
@Data
public class WorkChat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 名称 */
    @Column(nullable = false, length = 100)
    private String name;
    
    /** 工作室ID */
    @Column(name = "workroom_id", nullable = false)
    private Long workroomId;
    
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}