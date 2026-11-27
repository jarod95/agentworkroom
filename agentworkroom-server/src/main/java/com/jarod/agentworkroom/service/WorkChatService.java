package com.jarod.agentworkroom.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jarod.agentworkroom.model.WorkChat;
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
    @Transactional
    public WorkChat add(WorkChat workChat) {
        return workChatRepository.save(workChat);
    }

    /**
     * 根据ID删除工作聊天
     */
    @Transactional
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
        return workChatRepository.findAllByOrderByIdDesc();
    }

    /**
     * 根据工作室ID查询所有工作聊天
     */
    public List<WorkChat> findByWorkroomId(Long workroomId) {
        return workChatRepository.findByWorkroomId(workroomId);
    }

	public List<WorkChat> findTop10() {
		return workChatRepository.findTop10ByOrderByIdDesc();
	}
}
