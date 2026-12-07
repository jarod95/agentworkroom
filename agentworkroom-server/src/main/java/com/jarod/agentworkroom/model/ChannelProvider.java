package com.jarod.agentworkroom.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import jakarta.persistence.Column;

/** 通信提供商 */
@Entity
@Table(name = "system_channel_provider")
@Data
public class ChannelProvider {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
 // ==================== 基础标识 ====================
    
    /** 通信ID */
    @Column(name = "channel_id", nullable = false)
    private Long channelId;

    /** 服务器域名 */
    @Column(name = "host",nullable = false, length = 100)
    private String host;

    /** 端口 */
    @Column(name = "端口", nullable = false)
    private Integer port;
    
    /** 用户名 */
    @Column(nullable = false, length = 100)
    private String username;
    
    /** 密码 */
    @Column(nullable = false, length = 100)
    private String password;
    
    /** 项目工作ID */
    @Column(name = "work_chat_id", nullable = false)
    private Long workChatId;

    /** 是否启用 */
    @Column(name = "enabled", nullable = false)
    private boolean enabled;

}