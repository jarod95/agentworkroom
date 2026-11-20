package com.jarod.agentworkroom.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
}
