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

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;

/** 
 * 工作室
 * 以下对象为一对多映射关系:
 * 
 * WorkroomEmployee
 * WorkroomSkill
 * WorkroomTools
 * 
 *  */
@Entity
@Table(name = "system_workroom")
@Data
public class Workroom {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 名称 */
    @Column(nullable = false, unique=true, length = 100)
    private String name;
    
    /** 
     * 工作区
     * 
     * 选择框 数据从WorkspaceControll findAll 获取
     *  */
    @Column(name = "workspace_id", nullable = false)
    private Long workspaceId;
    /** 
     * 是否启用计划模式
     * 
     *  */
    @Column(name = "enable_plan", nullable = false)
    private boolean enablePlan;
    /** 
     * 权限规则
     * 
     * 单选，
     **DEFAULT（默认）**：所有操作都需要显式许可规则。
	 **ACCEPT_EDITS（允许编辑）**：工作目录内的文件修改操作自动放行。
	 **EXPLORE（浏览模式）**：只读模式；所有修改类工具请求均拒绝。
	 **BYPASS（绕过校验）**：无需规则校验，允许执行全部操作。
	 **DONT_ASK（禁止询问）**：原本需要弹窗确认（ASK）的判定降级为拒绝（DENY），适用于无人值守运行场景。
     * 
     *  */
    @Column(name = "permission_rule", nullable = false, length=30)
    private String permissionRule;
    
    /** 
     * 负责人
     * 
     * 选择框 数据从EmployeeControll findAll 获取
     *  */
    @Column(name = "manager‌_id", nullable = false)
    private Long manager‌Id;
    
    /** 文件目录 */
    @Column(name="file_path", nullable = false, unique=true, length = 100)
    private String filePath;
    
    /** 
     * 介绍
     * 
     *  3行编辑器
     *  */
    @Column(nullable = true, length = 200)
    private String descript;
    
    /**
     * 团队
     * 可选
     */
    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @JoinTable(
        name = "system_workroom_employee",          // 中间表名
        joinColumns = @JoinColumn(name = "workroom_id"),      // 当前方（一）外键
        inverseJoinColumns = @JoinColumn(name = "employee_id") // 对方（多）外键
    )
    private List<Employee> employes = new ArrayList<>();
    
    /**
     * MCP
     * 可选
     */
    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @JoinTable(
        name = "system_workroom_mcp",          // 中间表名
        joinColumns = @JoinColumn(name = "workroom_id"),      // 当前方（一）外键
        inverseJoinColumns = @JoinColumn(name = "mcp_id") // 对方（多）外键
    )
    private List<Mcp> mcps = new ArrayList<>();

    /**
     * 知识库
     * 可选
     */
    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @JoinTable(
        name = "system_workroom_skill",          // 中间表名
        joinColumns = @JoinColumn(name = "workroom_id"),      // 当前方（一）外键
        inverseJoinColumns = @JoinColumn(name = "skill_id") // 对方（多）外键
    )
    private List<Skill> skills = new ArrayList<>();
}