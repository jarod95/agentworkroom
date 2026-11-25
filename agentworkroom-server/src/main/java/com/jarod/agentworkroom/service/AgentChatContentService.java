package com.jarod.agentworkroom.service;

import java.time.LocalDateTime;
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
    	agentChatContent.setRole(AgentChatContent.ROLE_USER);
    	agentChatContent.setCreatedAt(LocalDateTime.now());
    	agentChatContent.setUserId("0");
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
    	List<AgentChatContent> list=this.findAllByAgentChatId(agentChatId);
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
    public List<AgentChatContent> findAllByAgentChatId(Long agentChatId) {
        return agentChatContentRepository.findAllByAgentChatId(agentChatId);
    }

    /**
     * 根据智能体聊天内容ID查询聊天内容
     */
    public AgentChatContent findByAnswerAgentChatContentId(Long agentChatContentId) {
        return agentChatContentRepository.findByAnswerAgentChatContentId(agentChatContentId);
    }
    
    public void reply(Long id, String content, String text) {
    	AgentChatContent agentChatContent=this.findById(id);
    	this.reply(agentChatContent, content, text);
    }
    public void reply(AgentChatContent agentChatContent, String content, String text) {
    	AgentChatContent reply=new AgentChatContent();
    	reply.setAgentChatId(agentChatContent.getAgentChatId());
    	reply.setAnswerAgentChatContentId(agentChatContent.getId());
    	reply.setContent(content);
    	reply.setTextContent(text);
    	reply.setCreatedAt(LocalDateTime.now());
    	reply.setRole(AgentChatContent.ROLE_ASSISTANT);
    	reply.setUserId(agentChatContent.getUserId());
    	agentChatContentRepository.save(reply);
    	
    }
}
