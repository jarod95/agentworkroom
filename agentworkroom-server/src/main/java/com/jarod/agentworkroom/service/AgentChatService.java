package com.jarod.agentworkroom.service;

import java.time.LocalDateTime;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jarod.agentworkroom.model.AgentChat;
import com.jarod.agentworkroom.model.AgentChatContent;
import com.jarod.agentworkroom.repository.AgentChatRepository;
import com.jarod.agentworkroom.service.agent.AgentChatManagerService;

@Service
public class AgentChatService {

    @Autowired
    private AgentChatRepository agentChatRepository;
    @Autowired
    private AgentChatContentService agentChatContentService;
    @Autowired
    private AgentChatManagerService agentChatManagerService;
    
    /**
     * 新增智能体聊天
     */
    @Transactional
    public AgentChat add(AgentChat agentChat) {
    	String content=agentChat.getName();
    	if (StringUtils.isBlank(content)) {
    		content=".";
    	}
    	String name=StringUtils.isNotBlank(agentChat.getPrompt())?agentChat.getPrompt():content;
    	if (name.length()>60) {
    		name=name.substring(0, 60);
    	}
    	agentChat.setName(name);
    	agentChat.setCreatedAt(LocalDateTime.now());
    	agentChat = agentChatRepository.save(agentChat);
    	
    	AgentChatContent agentChatConent=new AgentChatContent();
    	agentChatConent.setRole(AgentChatContent.ROLE_USER);
    	agentChatConent.setCreatedAt(agentChat.getCreatedAt());
    	agentChatConent.setAgentChatId(agentChat.getId());
    	agentChatConent.setContent(content);
    	agentChatConent.setUserId("0");
    	
    	agentChatContentService.add(agentChatConent);
    	return agentChat;
    }

    /**
     * 根据ID删除智能体聊天
     */
    @Transactional
    public void deleteById(Long id) {
    	agentChatContentService.deleteByAgentChatId(id);
        agentChatRepository.deleteById(id);
        agentChatManagerService.removeAgent(id);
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

    /**
     * 查询前10条智能体聊天
     */
	public List<AgentChat> findTop10() {
		return agentChatRepository.findTop10ByOrderByIdDesc();
	}
    
    
}
