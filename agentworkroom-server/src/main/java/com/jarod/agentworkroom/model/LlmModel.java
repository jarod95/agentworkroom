package com.jarod.agentworkroom.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import jakarta.persistence.Column;

/** 大模型 */
@Entity
@Table(name = "system_llm_model")
@Data
public class LlmModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
 // ==================== 基础标识 ====================
    
    /** 大模型ID */
    @Column(name = "llm_id", nullable = false)
    private Long llmId;

    /** 模型唯一标识，如 gpt-4o, qwen-max, claude-3.5-sonnet */
    @Column(name = "model_id",nullable = false, unique = true, length = 100)
    private String modelId;

    
    /** 最大上下文窗口长度（Token数），如 128000, 1000000 */
    @Column(name = "context_window", nullable = false)
    private Integer contextWindow;

    /** 最大输出Token数 */
    @Column(name = "max_output_tokens")
    private Integer maxOutputTokens;

    // ==================== 多模态能力 ====================

    /** 是否支持图片/视觉理解输入 */
    @Column(name = "vision_supported", nullable = false)
    private Boolean visionSupported = false;

    /** 是否支持音频输入 */
    @Column(name = "audio_input_supported", nullable = false)
    private Boolean audioInputSupported = false;

    /** 是否支持视频输入 */
    @Column(name = "video_input_supported", nullable = false)
    private Boolean videoInputSupported = false;

    /** 是否支持深度思考/推理模式（如 enableThinking） */
    @Column(name = "thinking_supported", nullable = false)
    private Boolean thinkingSupported = false;

    /** 是否支持流式输出 */
    @Column(name = "embedding_supported", nullable = false)
    private Boolean embeddingSupported = false;
    
    /** 是否支持流式输出 */
    @Column(name = "stream_supported", nullable = false)
    private Boolean streamSupported = true;

    /** 是否支持 Function Calling / Tool Use */
    @Column(name = "function_calling_supported", nullable = false)
    private Boolean functionCallingSupported = false;

    // ==================== 默认生成参数 ====================

    /** 默认采样温度，范围 0.0 ~ 2.0 */
    @Column(name = "default_temperature")
    private Double defaultTemperature=null;

    /** 默认 Top-P 采样值，范围 0.0 ~ 1.0 */
    @Column(name = "default_top_p")
    private Double defaultTopP=null;

}