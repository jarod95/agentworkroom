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

import com.jarod.agentworkroom.model.Skill;
import com.jarod.agentworkroom.service.SkillService;

@RestController
@RequestMapping("/api/skill")
public class SkillController {

    @Autowired
    private SkillService skillService;

    /**
     * 新增技能
     */
    @PostMapping
    public Object add(@RequestBody Skill skill) {
        return skillService.add(skill);
    }

    /**
     * 修改技能
     */
    @PutMapping
    public Object update(@RequestBody Skill skill) {
        return skillService.update(skill);
    }

    /**
     * 根据ID删除技能
     */
    @DeleteMapping("/{id}")
    public Object delete(@PathVariable Long id) {
        skillService.deleteById(id);
        return null;
    }

    /**
     * 根据ID查询技能
     */
    @GetMapping("/{id}")
    public Object findById(@PathVariable Long id) {
        return skillService.findById(id);
    }

    /**
     * 查询所有技能
     */
    @GetMapping
    public Object findAll() {
        return skillService.findAll();
    }
}
