package com.jarod.agentworkroom.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.persistence.Column;

/** 工具 */
@Entity
@Table(name = "system_tools")
@Data
@NoArgsConstructor
public class Tools {
	public Tools(String name,String descript) {
		this.name = name;
		this.descript = descript;
	}
	
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 名称 */
    @Column(nullable = false, length = 100)
    private String name;
    
    /** 是否启用 */
    @Column(nullable = false)
    private Boolean enable = true;
    
    /** 介绍 */
    @Column(nullable = true, length = 200)
    private String descript;
    
}