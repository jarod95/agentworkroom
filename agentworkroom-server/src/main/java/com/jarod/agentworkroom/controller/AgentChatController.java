package com.jarod.agentworkroom.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.jarod.agentworkroom.model.AgentChat;
import com.jarod.agentworkroom.service.AgentChatService;

@RestController
@RequestMapping("/api/agent-chat")
public class AgentChatController {

    @Autowired
    private AgentChatService agentChatService;

    /**
     * 新增智能体聊天
     */
    @PostMapping
    public Object add(@RequestBody AgentChat agentChat) {
        return agentChatService.add(agentChat);
    }

    /**
     * 根据ID删除智能体聊天（级联删除聊天内容）
     */
    @DeleteMapping("/{id}")
    public Object delete(@PathVariable Long id) {
        agentChatService.deleteById(id);
        return null;
    }

    /**
     * 根据ID查询智能体聊天
     */
    @GetMapping("/{id}")
    public Object findById(@PathVariable Long id) {
        return agentChatService.findById(id);
    }

    /**
     * 查询所有智能体聊天
     */
    @GetMapping
    public Object findAll() {
        return agentChatService.findAll();
    }
    /**
     * 查询10个智能体聊天
     */
    @GetMapping("/top10")
    public Object findTop10() {
        return agentChatService.findTop10();
    }
}
