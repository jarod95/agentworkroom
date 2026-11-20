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

import com.jarod.agentworkroom.model.LlmModel;
import com.jarod.agentworkroom.service.LlmModelService;

@RestController
@RequestMapping("/api/llm-model")
public class LlmModelController {

    @Autowired
    private LlmModelService llmModelService;

    /**
     * 新增大模型
     */
    @PostMapping
    public LlmModel add(@RequestBody LlmModel llmModel) {
        return llmModelService.add(llmModel);
    }

    /**
     * 修改大模型
     */
    @PutMapping
    public LlmModel update(@RequestBody LlmModel llmModel) {
        return llmModelService.update(llmModel);
    }

    /**
     * 根据ID删除大模型
     */
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        llmModelService.deleteById(id);
    }

    /**
     * 根据ID查询大模型
     */
    @GetMapping("/{id}")
    public LlmModel findById(@PathVariable Long id) {
        return llmModelService.findById(id);
    }

    /**
     * 查询所有大模型
     */
    @GetMapping
    public List<LlmModel> findAll() {
        return llmModelService.findAll();
    }

    /**
     * 根据大模型供应商ID查询所有模型
     */
    @GetMapping("/by-llm/{llmId}")
    public List<LlmModel> findByLlmId(@PathVariable Long llmId) {
        return llmModelService.findByLlmId(llmId);
    }
}
