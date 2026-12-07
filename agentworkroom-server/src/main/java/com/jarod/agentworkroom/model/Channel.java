package com.jarod.agentworkroom.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.persistence.Column;

/** 
 * 通信
 * 
 * 以下对象为一对多映射关系:
 * ChannelProvider
 * 
 * */
@Entity
@Table(name = "system_channel")
@Data
@NoArgsConstructor
public class Channel {
	public Channel(String name,String provider, String descript) {
		this.name = name;
		this.provider = provider;
		this.descript = descript;
	}

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 名称，如 "开放实时通信" */
    @Column(nullable = false, length = 60, updatable=false)
    private String name;

    /** 协议/服务商，如 XMPP */
    @Column(nullable = false, length = 30, updatable=false)
    private String provider;
    
    /** 介绍 */
    @Column(nullable = false, length = 200, updatable=false)
    private String descript;
}