package com.jarod.agentworkroom.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import jakarta.persistence.Column;

/** 工作室技能 */
@Entity
@Table(name = "system_workroom_skill")
@Data
public class WorkroomSkill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 工作室ID */
    @Column(name = "workroom_id", nullable = false)
    private Long workroomId;
    
    /** 技能ID */
    @Column(name = "skill_id", nullable = false)
    private Long skillId;
    
}