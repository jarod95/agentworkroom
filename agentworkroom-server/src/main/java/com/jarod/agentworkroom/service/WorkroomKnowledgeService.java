package com.jarod.agentworkroom.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jarod.agentworkroom.model.WorkroomKnowledge;
import com.jarod.agentworkroom.repository.WorkroomKnowledgeRepository;

@Service
public class WorkroomKnowledgeService {

    @Autowired
    private WorkroomKnowledgeRepository workroomKnowledgeRepository;

    /**
     * 新增工作室知识库关联
     */
    @Transactional
    public WorkroomKnowledge add(WorkroomKnowledge workroomKnowledge) {
        return workroomKnowledgeRepository.save(workroomKnowledge);
    }

    /**
     * 修改工作室知识库关联
     */
    @Transactional
    public WorkroomKnowledge update(WorkroomKnowledge workroomKnowledge) {
        return workroomKnowledgeRepository.save(workroomKnowledge);
    }

    /**
     * 根据ID删除工作室知识库关联
     */
    @Transactional
    public void deleteById(Long id) {
        workroomKnowledgeRepository.deleteById(id);
    }

    /**
     * 根据ID查询工作室知识库关联
     */
    public WorkroomKnowledge findById(Long id) {
        return workroomKnowledgeRepository.findById(id).orElse(null);
    }

    /**
     * 查询所有工作室知识库关联
     */
    public List<WorkroomKnowledge> findAll() {
        return workroomKnowledgeRepository.findAll();
    }

    /**
     * 根据工作室ID查询所有关联的知识库
     */
    public List<WorkroomKnowledge> findByWorkroomId(Long workroomId) {
        return workroomKnowledgeRepository.findByWorkroomId(workroomId);
    }
}
