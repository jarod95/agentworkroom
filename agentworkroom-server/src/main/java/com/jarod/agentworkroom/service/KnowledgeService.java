package com.jarod.agentworkroom.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jarod.agentworkroom.model.Knowledge;
import com.jarod.agentworkroom.repository.KnowledgeRepository;

@Service
public class KnowledgeService {

    @Autowired
    private KnowledgeRepository knowledgeRepository;

    /**
     * 新增知识库
     */
    @Transactional
    public Knowledge add(Knowledge knowledge) {
        return knowledgeRepository.save(knowledge);
    }

    /**
     * 修改知识库
     */
    @Transactional
    public Knowledge update(Knowledge knowledge) {
        return knowledgeRepository.save(knowledge);
    }

    /**
     * 根据ID删除知识库
     */
    @Transactional
    public void deleteById(Long id) {
        knowledgeRepository.deleteById(id);
    }

    /**
     * 根据ID查询知识库
     */
    public Knowledge findById(Long id) {
        return knowledgeRepository.findById(id).orElse(null);
    }

    /**
     * 查询所有知识库
     */
    public List<Knowledge> findAll() {
        return knowledgeRepository.findAll();
    }
}
