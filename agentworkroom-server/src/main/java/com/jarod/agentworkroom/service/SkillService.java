package com.jarod.agentworkroom.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import jakarta.transaction.Transactional;

import com.jarod.agentworkroom.model.Skill;
import com.jarod.agentworkroom.repository.SkillRepository;

@Service
public class SkillService {

    @Autowired
    private SkillRepository skillRepository;

    /**
     * 新增技能
     */
    @Transactional(rollbackOn=Throwable.class)
    public Skill add(Skill skill) {
        return skillRepository.save(skill);
    }

    /**
     * 修改技能
     */
    @Transactional(rollbackOn=Throwable.class)
    public Skill update(Skill skill) {
        return skillRepository.save(skill);
    }

    /**
     * 根据ID删除技能
     */
    @Transactional(rollbackOn=Throwable.class)
    public void deleteById(Long id) {
        skillRepository.deleteById(id);
    }

    /**
     * 根据ID查询技能
     */
    public Skill findById(Long id) {
        return skillRepository.findById(id).orElse(null);
    }

    /**
     * 查询所有技能
     */
    public List<Skill> findAll() {
        return skillRepository.findAll();
    }
}
