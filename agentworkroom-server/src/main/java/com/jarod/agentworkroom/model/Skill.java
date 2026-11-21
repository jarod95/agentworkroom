package com.jarod.agentworkroom.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import jakarta.persistence.Column;

/** 技能 */
@Entity
@Table(name = "system_skill")
@Data
public class Skill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 名称 */
    @Column(nullable = false, length = 100)
    private String name;

    /** 类型 file:文件系统 git:GIT仓库 */
    @Column(nullable = false, length = 100)
    private String type;
    
    /** 地址 */
    @Column(nullable = false, length = 200)
    private String location;
    
    /** 介绍 */
    @Column(nullable = true, length = 200)
    private String descript;
    
}