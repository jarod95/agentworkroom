package com.jarod.agentworkroom.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import jakarta.transaction.Transactional;

import com.jarod.agentworkroom.model.Llm;
import com.jarod.agentworkroom.repository.LlmRepository;

@Service
public class LlmService {

    @Autowired
    private LlmRepository llmRepository;

    /**
     * 新增大模型供应商
     */
    @Transactional(rollbackOn=Throwable.class)
    public Llm add(Llm llm) {
        return llmRepository.save(llm);
    }

    /**
     * 修改大模型供应商
     */
    @Transactional(rollbackOn=Throwable.class)
    public Llm update(Llm llm) {
        return llmRepository.save(llm);
    }

    /**
     * 根据ID删除大模型供应商
     */
    @Transactional(rollbackOn=Throwable.class)
    public void deleteById(Long id) {
        llmRepository.deleteById(id);
    }

    /**
     * 根据ID查询大模型供应商
     */
    public Llm findById(Long id) {
        return llmRepository.findById(id).orElse(null);
    }

    /**
     * 查询所有大模型供应商
     */
    public List<Llm> findAll() {
        return llmRepository.findAll();
    }
}
