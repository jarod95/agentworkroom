package com.jarod.agentworkroom.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

import jakarta.persistence.Column;

/** 
 * 大模型供应商 
 * 
 * 以下对象为一对多映射关系:
 * LlmModel
 * 
 * */
@Entity
@Table(name = "system_llm")
@Data
@NoArgsConstructor
public class Llm {
	public Llm(String name,String provider,String baseUrl) {
		this.name = name;
		this.provider = provider;
		this.baseUrl = baseUrl;
	}

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 配置名称，如 "生产环境通义千问" */
    @Column(nullable = false, length = 30, updatable=false)
    private String name;

    /** 服务商/模型厂商标识，如 openai, dashscope, azure-openai */
    @Column(nullable = false, length = 20, updatable=false)
    private String provider;

    /** API Base URL */
    @Column(name = "base_url", nullable = false, length = 100)
    private String baseUrl;

    /**
     * API Key / Token（建议加密存储，此处仅做字段映射示意）
     * 生产环境应配合 AttributeConverter 或应用层加解密
     */
    @Column(name = "api_key", nullable = true, length = 200)
    private String apiKey;

    /** 请求超时时间（秒） */
    @Column(name = "timeout_seconds", nullable = true)
    private Integer timeoutSeconds;

}