package com.jarod.agentworkroom.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

import jakarta.persistence.Column;

/** 
 * 知识库
 * 
 *  */
@Entity
@Table(name = "system_knowledge")
@Data
public class Knowledge {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 名称 */
    @Column(nullable = false, unique=true, length = 100)
    private String name;
    
    /** 文件目录 */
    @Column(name="file_path", nullable = false, unique=true, length = 100)
    private String filePath;
    
    /** 
     * 介绍
     * 
     *  */
    @Column(length = 300)
    private String descript;
}
