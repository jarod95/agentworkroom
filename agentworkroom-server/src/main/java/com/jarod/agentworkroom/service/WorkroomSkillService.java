package com.jarod.agentworkroom.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jarod.agentworkroom.model.WorkroomSkill;
import com.jarod.agentworkroom.repository.WorkroomSkillRepository;

@Service
public class WorkroomSkillService {

    @Autowired
    private WorkroomSkillRepository workroomSkillRepository;

    /**
     * 新增工作室技能关联
     */
    @Transactional
    public WorkroomSkill add(WorkroomSkill workroomSkill) {
        return workroomSkillRepository.save(workroomSkill);
    }

    /**
     * 修改工作室技能关联
     */
    @Transactional
    public WorkroomSkill update(WorkroomSkill workroomSkill) {
        return workroomSkillRepository.save(workroomSkill);
    }

    /**
     * 根据ID删除工作室技能关联
     */
    @Transactional
    public void deleteById(Long id) {
        workroomSkillRepository.deleteById(id);
    }

    /**
     * 根据ID查询工作室技能关联
     */
    public WorkroomSkill findById(Long id) {
        return workroomSkillRepository.findById(id).orElse(null);
    }

    /**
     * 查询所有工作室技能关联
     */
    public List<WorkroomSkill> findAll() {
        return workroomSkillRepository.findAll();
    }

    /**
     * 根据工作室ID查询所有关联的技能
     */
    public List<WorkroomSkill> findByWorkroomId(Long workroomId) {
        return workroomSkillRepository.findByWorkroomId(workroomId);
    }
}
