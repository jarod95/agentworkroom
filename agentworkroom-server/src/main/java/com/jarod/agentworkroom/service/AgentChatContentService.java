package com.jarod.agentworkroom.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jarod.agentworkroom.model.AgentChatContent;
import com.jarod.agentworkroom.repository.AgentChatContentRepository;

@Service
public class AgentChatContentService {

    @Autowired
    private AgentChatContentRepository agentChatContentRepository;

    /**
     * 新增智能体聊天内容
     */
    @Transactional
    public AgentChatContent add(AgentChatContent agentChatContent) {
        return agentChatContentRepository.save(agentChatContent);
    }

    /**
     * 根据ID删除智能体聊天内容
     */
    @Transactional
    public void deleteById(Long id) {
        agentChatContentRepository.deleteById(id);
    }
    
    /**
     * 根据AgentChatID删除智能体聊天内容
     */
    @Transactional
    public void deleteByAgentChatId(Long agentChatId) {
    	List<AgentChatContent> list=this.findByAgentChatId(agentChatId);
        agentChatContentRepository.deleteAll(list);
    }

    /**
     * 根据ID查询智能体聊天内容
     */
    public AgentChatContent findById(Long id) {
        return agentChatContentRepository.findById(id).orElse(null);
    }


    /**
     * 根据智能体聊天ID查询所有聊天内容
     */
    public List<AgentChatContent> findByAgentChatId(Long agentChatId) {
        return agentChatContentRepository.findByAgentChatId(agentChatId);
    }
}
