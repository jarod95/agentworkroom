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

import com.jarod.agentworkroom.model.WorkroomKnowledge;
import com.jarod.agentworkroom.service.WorkroomKnowledgeService;

@RestController
@RequestMapping("/api/workroom-knowledge")
public class WorkroomKnowledgeController {

    @Autowired
    private WorkroomKnowledgeService workroomKnowledgeService;

    /**
     * 新增工作室知识库关联
     */
    @PostMapping
    public Object add(@RequestBody WorkroomKnowledge workroomKnowledge) {
        return workroomKnowledgeService.add(workroomKnowledge);
    }

    /**
     * 修改工作室知识库关联
     */
    @PutMapping
    public Object update(@RequestBody WorkroomKnowledge workroomKnowledge) {
        return workroomKnowledgeService.update(workroomKnowledge);
    }

    /**
     * 根据ID删除工作室知识库关联
     */
    @DeleteMapping("/{id}")
    public Object delete(@PathVariable Long id) {
        workroomKnowledgeService.deleteById(id);
        return null;
    }

    /**
     * 根据ID查询工作室知识库关联
     */
    @GetMapping("/{id}")
    public Object findById(@PathVariable Long id) {
        return workroomKnowledgeService.findById(id);
    }

    /**
     * 查询所有工作室知识库关联
     */
    @GetMapping
    public Object findAll() {
        return workroomKnowledgeService.findAll();
    }

    /**
     * 根据工作室ID查询所有关联的知识库
     */
    @GetMapping("/by-workroom/{workroomId}")
    public Object findByWorkroomId(@PathVariable Long workroomId) {
        return workroomKnowledgeService.findByWorkroomId(workroomId);
    }
}
