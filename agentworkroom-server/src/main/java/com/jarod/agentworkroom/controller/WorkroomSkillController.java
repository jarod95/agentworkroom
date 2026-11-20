package com.jarod.agentworkroom.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.jarod.agentworkroom.model.WorkroomSkill;
import com.jarod.agentworkroom.service.WorkroomSkillService;

@RestController
@RequestMapping("/api/workroom-skill")
public class WorkroomSkillController {

    @Autowired
    private WorkroomSkillService workroomSkillService;

    /**
     * 新增工作室技能关联
     */
    @PostMapping
    public WorkroomSkill add(@RequestBody WorkroomSkill workroomSkill) {
        return workroomSkillService.add(workroomSkill);
    }

    /**
     * 修改工作室技能关联
     */
    @PutMapping
    public WorkroomSkill update(@RequestBody WorkroomSkill workroomSkill) {
        return workroomSkillService.update(workroomSkill);
    }

    /**
     * 根据ID删除工作室技能关联
     */
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        workroomSkillService.deleteById(id);
    }

    /**
     * 根据ID查询工作室技能关联
     */
    @GetMapping("/{id}")
    public WorkroomSkill findById(@PathVariable Long id) {
        return workroomSkillService.findById(id);
    }

    /**
     * 查询所有工作室技能关联
     */
    @GetMapping
    public List<WorkroomSkill> findAll() {
        return workroomSkillService.findAll();
    }

    /**
     * 根据工作室ID查询所有关联的技能
     */
    @GetMapping("/by-workroom/{workroomId}")
    public List<WorkroomSkill> findByWorkroomId(@PathVariable Long workroomId) {
        return workroomSkillService.findByWorkroomId(workroomId);
    }
}
