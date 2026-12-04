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
import com.jarod.agentworkroom.service.agent.discover.ModelCapabilityService;

@RestController
@RequestMapping("/api/llm-model")
public class LlmModelController {

    @Autowired
    private LlmModelService llmModelService;
    @Autowired
    private ModelCapabilityService modelCapabilityService;

    /**
     * 新增大模型
     */
    @PostMapping
    public Object add(@RequestBody LlmModel llmModel) {
        return llmModelService.add(llmModel);
    }

    /**
     * 修改大模型
     */
    @PutMapping
    public Object update(@RequestBody LlmModel llmModel) {
        return llmModelService.update(llmModel);
    }

    /**
     * 根据ID删除大模型
     */
    @DeleteMapping("/{id}")
    public Object delete(@PathVariable Long id) {
        llmModelService.deleteById(id);
        return null;
    }

    /**
     * 根据ID查询大模型
     */
    @GetMapping("/{id}")
    public Object findById(@PathVariable Long id) {
        return llmModelService.findById(id);
    }

    /**
     * 查询所有大模型
     */
    @GetMapping
    public Object findAll() {
        return llmModelService.findAll();
    }

    /**
     * 根据大模型供应商ID查询所有模型
     */
    @GetMapping("/by-llm/{llmId}")
    public Object findByLlmId(@PathVariable Long llmId) {
        return llmModelService.findByLlmId(llmId);
    }

    /**
     * 根据大模型供应商ID检测支持的所有模型
     */
    @GetMapping("/discover-llm/{llmId}")
    public Object discoverByLlmId(@PathVariable Long llmId) {
        return modelCapabilityService.discover(llmId);
    }
}
