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

/** 工作聊天内容 */
@Entity
@Table(name = "system_work_chat_content")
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
    @Column(name = "user_id", nullable = true, length = 60)
    private String userId;
    
    /** 内容 */
    @Lob
    @Column(nullable = false)
    private String content;
    
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}