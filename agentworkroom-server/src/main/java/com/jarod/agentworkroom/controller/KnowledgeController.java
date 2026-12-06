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

import com.jarod.agentworkroom.model.Knowledge;
import com.jarod.agentworkroom.service.KnowledgeService;

@RestController
@RequestMapping("/api/knowledge")
public class KnowledgeController {

    @Autowired
    private KnowledgeService knowledgeService;

    /**
     * 新增知识库
     */
    @PostMapping
    public Object add(@RequestBody Knowledge knowledge) throws Exception {
        return knowledgeService.add(knowledge);
    }

    /**
     * 修改知识库
     */
    @PutMapping
    public Object update(@RequestBody Knowledge knowledge) throws Exception {
        return knowledgeService.update(knowledge);
    }

    /**
     * 根据ID删除知识库
     */
    @DeleteMapping("/{id}")
    public Object delete(@PathVariable Long id) throws Exception {
        knowledgeService.deleteById(id);
        return null;
    }

    /**
     * 根据ID查询知识库
     */
    @GetMapping("/{id}")
    public Object findById(@PathVariable Long id) {
        return knowledgeService.findById(id);
    }

    /**
     * 查询所有知识库
     */
    @GetMapping
    public Object findAll() {
        return knowledgeService.findAll();
    }

    /**
     * 根据名称查询知识库
     */
    @GetMapping("/by-name/{name}")
    public Object findByName(@PathVariable String name) {
        return knowledgeService.findByName(name);
    }

    /**
     * 根据文件路径查询知识库
     */
    @GetMapping("/by-file-path")
    public Object findByFilePath(String filePath) {
        return knowledgeService.findByFilePath(filePath);
    }
}