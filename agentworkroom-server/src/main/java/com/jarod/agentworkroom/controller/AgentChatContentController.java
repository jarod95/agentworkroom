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

import com.jarod.agentworkroom.model.AgentChatContent;
import com.jarod.agentworkroom.service.AgentChatContentService;

@RestController
@RequestMapping("/api/agent-chat-content")
public class AgentChatContentController {

    @Autowired
    private AgentChatContentService agentChatContentService;

    /**
     * 新增智能体聊天内容
     */
    @PostMapping
    public AgentChatContent add(@RequestBody AgentChatContent agentChatContent) {
        return agentChatContentService.add(agentChatContent);
    }

    /**
     * 根据ID删除智能体聊天内容
     */
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        agentChatContentService.deleteById(id);
    }

    /**
     * 根据ID查询智能体聊天内容
     */
    @GetMapping("/{id}")
    public AgentChatContent findById(@PathVariable Long id) {
        return agentChatContentService.findById(id);
    }

    /**
     * 根据智能体聊天ID查询所有聊天内容
     */
    @GetMapping("/by-chat/{agentChatId}")
    public List<AgentChatContent> findByAgentChatId(@PathVariable Long agentChatId) {
        return agentChatContentService.findByAgentChatId(agentChatId);
    }
}
