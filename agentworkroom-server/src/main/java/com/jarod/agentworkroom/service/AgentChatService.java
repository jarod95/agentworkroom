package com.jarod.agentworkroom.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jarod.agentworkroom.model.AgentChat;
import com.jarod.agentworkroom.repository.AgentChatRepository;

@Service
public class AgentChatService {

    @Autowired
    private AgentChatRepository agentChatRepository;
    @Autowired
    private AgentChatContentService agentChatContentService;

    /**
     * 新增智能体聊天
     */
    @Transactional
    public AgentChat add(AgentChat agentChat) {
        return agentChatRepository.save(agentChat);
    }

    /**
     * 根据ID删除智能体聊天
     */
    @Transactional
    public void deleteById(Long id) {
    	agentChatContentService.deleteByAgentChatId(id);
        agentChatRepository.deleteById(id);
    }

    /**
     * 根据ID查询智能体聊天
     */
    public AgentChat findById(Long id) {
        return agentChatRepository.findById(id).orElse(null);
    }

    /**
     * 查询所有智能体聊天
     */
    public List<AgentChat> findAll() {
        return agentChatRepository.findAllByOrderByIdDesc();
    }
}
