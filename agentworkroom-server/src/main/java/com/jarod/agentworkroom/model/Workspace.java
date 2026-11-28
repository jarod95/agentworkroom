package com.jarod.agentworkroom.model;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Data;
import jakarta.persistence.Column;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;

/** 工作区 */
@Entity
@Table(name = "system_workspace")
@Data
public class Workspace {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 名称 */
    @Column(nullable = false, unique=true, length = 100)
    private String name;
    
    /** 地址 */
    @Column(nullable = false, unique=true, length = 200)
    private String location;
    
    /** 介绍 */
    @Column(nullable = true, length = 200)
    private String descript;
    
    /**
     * MCP
     * 可选
     */
    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @JoinTable(
        name = "system_workspace_mcp",          // 中间表名
        joinColumns = @JoinColumn(name = "workspace_id"),      // 当前方（一）外键
        inverseJoinColumns = @JoinColumn(name = "mcp_id") // 对方（多）外键
    )
    private List<Mcp> mcps = new ArrayList<>();

    /**
     * 知识库
     * 可选
     */
    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @JoinTable(
        name = "system_workspace_skill",          // 中间表名
        joinColumns = @JoinColumn(name = "workspace_id"),      // 当前方（一）外键
        inverseJoinColumns = @JoinColumn(name = "skill_id") // 对方（多）外键
    )
    private List<Skill> skills = new ArrayList<>();
}
