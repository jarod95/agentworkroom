package com.jarod.agentworkroom.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import jakarta.persistence.Column;

/** MCP */
@Entity
@Table(name = "system_mcp")
@Data
public class Mcp {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 名称 */
    @Column(nullable = false, length = 100)
    private String name;

    /** 
     * 类型 
     * http:Streamable HTTP sse:SSE
     * 使用radioGroup
     *  */
    @Column(nullable = false, length = 100)
    private String type;
    
    /** URL */
    @Column(nullable = false, length = 200)
    private String url;
    
    /** 
     * 
     *  Header
     *  
     *  使用JSON编辑器
     *  
     *  */
    @Column(name="header_map", nullable = true, length = 200)
    private String headerMap;
    
}