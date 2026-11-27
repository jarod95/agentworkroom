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
     * 传输协议
     * 分别为： stdio sse http
     * 使用radioGroup
     *  */
    @Column(nullable = false, length = 100)
    private String transport;
    
    /** 
     * 执行命令 
     * 传输协议为 stdio 时显示和必填 否则不显示和选填
     * 
     *  */
    @Column(length = 100)
    private String command;
    

    /** 
     * 命令参数 （多个使用逗号分割） 
     * 传输协议为 stdio 时显示和选填 否则不显示和选填
     * 使用JSON编辑器，只能输入json数组，比如["--max-result=5", "--fetch-content-count=2"]
     * 
     *  */
    @Column(length = 600)
    private String args;
    
    /** 
     * 环境变量
     * 传输协议为 stdio 时显示和选填 否则不显示和选填
     * 使用JSON编辑器
     * 
     *  */
    @Column(length = 600)
    private String env;
    
    
    /** 
     * URL
     * 传输协议为 sse或http 时显示和必填 否则不显示和选填
     * 
     *  */
    @Column(length = 200)
    private String url;

    /** 
     * 
     *  headers
     *  传输协议为 sse或http 时显示和选填 否则不显示和选填
     *  使用JSON编辑器
     *  
     *  */
    @Column(length = 600)
    private String headers;
    

    /** 
     * 
     *  参数
     *  传输协议为 sse或http 时显示和选填 否则不显示和选填
     *  使用JSON编辑器
     *  
     *  */
    @Column(name="query_params",length = 600)
    private String queryParams;
    


    /** 
     * 
     *  是否允许调用tools
     *  默认true
     *  
     *  */
    @Column(name="tools_enabled", nullable=false)
    private Boolean toolsEnabled;
    

    /** 
     * 
     *  超时时间（秒）
     *  
     *  */
    @Column
    private Integer timeout;
    

    /** 
     * 
     *  连接超时时间（秒）
     *  
     *  */
    @Column(name="initialization_timeout")
    private Integer initializationTimeout;
}