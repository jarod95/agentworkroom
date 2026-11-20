package com.jarod.agentworkroom.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import jakarta.persistence.Column;

/** 
 * 工作室
 * 以下对象为一对多映射关系:
 * 
 * WorkroomEmployee
 * WorkroomKnowledge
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
    
    /** 工作区 */
    @Column(name = "workspace_id", nullable = false)
    private Long workspaceId;
    
    /** 文件目录 */
    @Column(name="file_path", nullable = false, unique=true, length = 100)
    private String filePath;
    
    /** 介绍 */
    @Column(nullable = false, length = 500)
    private String descript;
    
}