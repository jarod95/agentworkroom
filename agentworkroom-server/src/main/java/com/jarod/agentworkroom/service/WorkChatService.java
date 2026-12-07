package com.jarod.agentworkroom.service;

import java.time.LocalDateTime;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import jakarta.transaction.Transactional;

import com.jarod.agentworkroom.model.AgentChatContent;
import com.jarod.agentworkroom.model.WorkChat;
import com.jarod.agentworkroom.model.WorkChatContent;
import com.jarod.agentworkroom.repository.WorkChatRepository;

@Service
public class WorkChatService {

    @Autowired
    private WorkChatRepository workChatRepository;
    @Autowired
    private WorkChatContentService workChatContentService;
    /**
     * 新增工作聊天
     */
    @Transactional(rollbackOn=Throwable.class)
    public WorkChat add(WorkChat workChat) {
    	String content=workChat.getName();
    	if (StringUtils.isBlank(content)) {
    		content=".";
    	}
    	String name=content;
    	if (name.length()>60) {
    		name=name.substring(0, 60);
    	}
    	workChat.setName(name);
    	workChat.setCreatedAt(LocalDateTime.now());
    	workChat = workChatRepository.save(workChat);
    	
    	if (StringUtils.isNotBlank(workChat.getContent())) {
    		content=workChat.getContent();
    	}
    	
    	WorkChatContent workChatContent=new WorkChatContent();
    	workChatContent.setTaskId("1");
    	workChatContent.setWorkChatId(workChat.getId());
    	workChatContent.setTextContent(content);
        workChatContentService.addUser(workChatContent);
        return workChat;
    }

    /**
     * 根据ID删除工作聊天
     */
    @Transactional(rollbackOn=Throwable.class)
    public void deleteById(Long id) {
    	workChatContentService.deleteByWorkChatId(id);
        workChatRepository.deleteById(id);
    }

    /**
     * 根据ID查询工作聊天
     */
    public WorkChat findById(Long id) {
        return workChatRepository.findById(id).orElse(null);
    }

    /**
     * 查询所有工作聊天
     */
    public List<WorkChat> findAll() {
        return workChatRepository.findByTypeOrderByIdDesc(1);
    }

    /**
     * 根据工作室ID查询所有工作聊天
     */
    public List<WorkChat> findByWorkroomId(Long workroomId) {
        return workChatRepository.findByWorkroomId(workroomId);
    }

	public List<WorkChat> findTop10() {
		return workChatRepository.findTop10ByTypeOrderByIdDesc(1);
	}
}
