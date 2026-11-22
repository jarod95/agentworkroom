package com.jarod.agentworkroom.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jarod.agentworkroom.model.LlmModel;
import com.jarod.agentworkroom.repository.LlmModelRepository;
import com.jarod.agentworkroom.service.agent.AgentModelService;

import io.agentscope.core.credential.ModelCard;

@Service
public class LlmModelService {

    @Autowired
    private LlmModelRepository llmModelRepository;
    @Autowired
    private AgentModelService agentModelService;

    private void check(LlmModel llmModel) {
    	/*List<ModelCard> list=agentModelService.getModelCardsByLlmId(llmModel.getLlmId());
    	ModelCard thisModel=list.stream()
    			.filter(el->el.modelName().equals(llmModel.getModelId()))
    			.findFirst().orElseThrow();
    	llmModel.setContextWindow(thisModel.contextSize());
    	llmModel.setEmbeddingSupported(thisModel.displayName().contains("embed") || thisModel.modelName().contains("embed"));*/
    	llmModel.setEmbeddingSupported(llmModel.getModelId().contains("embed"));
    }
    
    /**
     * 新增大模型
     */
    @Transactional
    public LlmModel add(LlmModel llmModel) {
    	check(llmModel);
        return llmModelRepository.save(llmModel);
    }

    /**
     * 修改大模型
     */
    @Transactional
    public LlmModel update(LlmModel llmModel) {
    	check(llmModel);
        return llmModelRepository.save(llmModel);
    }

    /**
     * 根据ID删除大模型
     */
    @Transactional
    public void deleteById(Long id) {
        llmModelRepository.deleteById(id);
    }

    /**
     * 根据ID查询大模型
     */
    public LlmModel findById(Long id) {
        return llmModelRepository.findById(id).orElse(null);
    }

    /**
     * 查询所有大模型
     */
    public List<LlmModel> findAll() {
        return llmModelRepository.findAll();
    }

    /**
     * 根据大模型供应商ID查询所有模型
     */
    public List<LlmModel> findByLlmId(Long llmId) {
        return llmModelRepository.findByLlmId(llmId);
    }
}
