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

/** 智能体聊天内容 */
@Entity
@Table(name = "system_agent_chat_content",
	indexes = {
			@Index(name="agentchatcontent_agentchatid_index",columnList="agent_chat_id"),
			@Index(name="agentchatcontent_answeragentchatcontentid_index",columnList="answer_agent_chat_content_id")
		}
	)
@Data
public class AgentChatContent {
	public final static String ROLE_USER="user";
	public final static String ROLE_SYSTEM="system";
	public final static String ROLE_ASSISTANT="assistant";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 智能体聊天ID */
    @Column(name = "agent_chat_id", nullable = false)
    private Long agentChatId;
    
    /** 
     * 校色
     * 
     * system（系统）、user（用户）、assistant（助手）
     *  */
    @Column(nullable = false, length = 60)
    private String role;
    
    /** 用户ID */
    @Column(name = "user_id", nullable = true, length = 60)
    private String userId;
    

    /** 内容 */
    @Lob
    @Column
    private String content;
    
    /** 文本 */
    @Lob
    @Column(name="text_content", nullable = false)
    private String textContent;
    
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    /** 智能体聊天回复ID */
    @Column(name = "answer_agent_chat_content_id")
    private Long answerAgentChatContentId;
}