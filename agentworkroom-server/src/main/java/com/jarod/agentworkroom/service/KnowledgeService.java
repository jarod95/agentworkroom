package com.jarod.agentworkroom.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import jakarta.transaction.Transactional;

import com.jarod.agentworkroom.model.Knowledge;
import com.jarod.agentworkroom.repository.KnowledgeRepository;
import com.jarod.agentworkroom.service.rag.RagService;

@Service
public class KnowledgeService {

    @Autowired
    private KnowledgeRepository knowledgeRepository;
    
    @Autowired
    private RagService ragService;

    /**
     * 新增知识库
     */
    @Transactional(rollbackOn=Throwable.class)
    public Knowledge add(Knowledge knowledge) throws Exception {
    	knowledge = knowledgeRepository.save(knowledge);
    	ragService.create(knowledge.getId(), knowledge.getFilePath());
    	return knowledge;
    }

    /**
     * 修改知识库
     */
    @Transactional(rollbackOn=Throwable.class)
    public Knowledge update(Knowledge knowledge) throws Exception {
    	knowledge = knowledgeRepository.save(knowledge);
    	ragService.create(knowledge.getId(), knowledge.getFilePath());
    	
    	return knowledge;
    }

    /**
     * 根据ID删除知识库
     */
    @Transactional(rollbackOn=Throwable.class)
    public void deleteById(Long id) throws Exception {
        Knowledge knowledge = this.findById(id);
        if (knowledge != null) {
            knowledgeRepository.delete(knowledge);
        	ragService.remove(knowledge.getId());
        }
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

    /**
     * 根据名称查询知识库
     */
    public Knowledge findByName(String name) {
        return knowledgeRepository.findByName(name);
    }

    /**
     * 根据文件路径查询知识库
     */
    public Knowledge findByFilePath(String filePath) {
        return knowledgeRepository.findByFilePath(filePath);
    }
}