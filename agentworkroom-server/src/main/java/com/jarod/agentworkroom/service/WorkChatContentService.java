package com.jarod.agentworkroom.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jarod.agentworkroom.model.AgentChatContent;
import com.jarod.agentworkroom.model.WorkChatContent;
import com.jarod.agentworkroom.repository.WorkChatContentRepository;

@Service
public class WorkChatContentService {

    @Autowired
    private WorkChatContentRepository workChatContentRepository;

    /**
     * 新增工作聊天内容
     */
    @Transactional
    public WorkChatContent add(WorkChatContent workChatContent) {
    	workChatContent.setRole(AgentChatContent.ROLE_USER);
    	workChatContent.setCreatedAt(LocalDateTime.now());
    	workChatContent.setUserId("0");
        return workChatContentRepository.save(workChatContent);
    }

    /**
     * 根据ID删除工作聊天内容
     */
    @Transactional
    public void deleteById(Long id) {
        workChatContentRepository.deleteById(id);
    }

    /**
     * 根据WorkChatID删除工作聊天内容
     */
    @Transactional
    public void deleteByWorkChatId(Long workChatId) {
    	List<WorkChatContent> list=this.findByWorkChatId(workChatId);
        workChatContentRepository.deleteAll(list);
    }

    /**
     * 根据ID查询工作聊天内容
     */
    public WorkChatContent findById(Long id) {
        return workChatContentRepository.findById(id).orElse(null);
    }

    /**
     * 根据工作聊天ID查询所有聊天内容
     */
    public List<WorkChatContent> findByWorkChatId(Long workChatId) {
        return workChatContentRepository.findByWorkChatId(workChatId);
    }

    /**
     * 根据回复的工作聊天内容ID查询聊天内容
     */
    public WorkChatContent findByAnswerWorkChatContentId(Long answerWorkChatContentId) {
        return workChatContentRepository.findByAnswerWorkChatContentId(answerWorkChatContentId);
    }

    public void reply(Long id, String content, String text, String taskId, Boolean approveNeed) {
    	WorkChatContent chatContent=this.findById(id);
    	this.reply(chatContent, content, text, taskId, approveNeed);
    }
	public void reply(WorkChatContent chatContent, String content, String text, String taskId, Boolean approveNeed) {
		WorkChatContent reply=new WorkChatContent();
    	reply.setWorkChatId(chatContent.getWorkChatId());
    	reply.setAnswerWorkChatContentId(chatContent.getId());
    	reply.setContent(content);
    	reply.setTextContent(text);
    	reply.setCreatedAt(LocalDateTime.now());
    	reply.setRole(AgentChatContent.ROLE_ASSISTANT);
    	reply.setUserId(chatContent.getUserId());
    	reply.setTaskId(taskId);
    	reply.setApproveNeed(approveNeed);
    	workChatContentRepository.save(reply);
	}
}
