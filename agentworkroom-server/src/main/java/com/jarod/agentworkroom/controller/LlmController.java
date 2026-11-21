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

import com.jarod.agentworkroom.model.Llm;
import com.jarod.agentworkroom.service.LlmService;

@RestController
@RequestMapping("/api/llm")
public class LlmController {

    @Autowired
    private LlmService llmService;

    /**
     * 新增大模型供应商
     */
    @PostMapping
    public Object add(@RequestBody Llm llm) {
        return llmService.add(llm);
    }

    /**
     * 修改大模型供应商
     */
    @PutMapping
    public Object update(@RequestBody Llm llm) {
        return llmService.update(llm);
    }

    /**
     * 根据ID查询大模型供应商
     */
    @GetMapping("/{id}")
    public Object findById(@PathVariable Long id) {
        return llmService.findById(id);
    }

    /**
     * 查询所有大模型供应商
     */
    @GetMapping
    public Object findAll() {
        return llmService.findAll();
    }
}
