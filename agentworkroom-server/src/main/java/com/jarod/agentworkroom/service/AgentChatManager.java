package com.jarod.agentworkroom.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jarod.agentworkroom.model.AgentChat;
import com.jarod.agentworkroom.repository.AgentChatRepository;

import io.agentscope.extensions.model.ollama.OllamaChatModel;

@Service
public class AgentChatManager {
    @Autowired
    private AgentChatContentService agentChatContentService;
    
    public void test() {
    }
}
