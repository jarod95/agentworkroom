package com.jarod.agentworkroom.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import jakarta.transaction.Transactional;

import com.jarod.agentworkroom.model.Tools;
import com.jarod.agentworkroom.repository.ToolsRepository;

@Service
public class ToolsService {

    @Autowired
    private ToolsRepository toolsRepository;

    /**
     * 新增工具
     */
    @Transactional(rollbackOn=Throwable.class)
    public Tools add(Tools tools) {
        return toolsRepository.save(tools);
    }

    /**
     * 修改工具
     */
    @Transactional(rollbackOn=Throwable.class)
    public Tools update(Tools tools) {
        return toolsRepository.save(tools);
    }

    /**
     * 根据ID删除工具
     */
    @Transactional(rollbackOn=Throwable.class)
    public void deleteById(Long id) {
        toolsRepository.deleteById(id);
    }

    /**
     * 根据ID查询工具
     */
    public Tools findById(Long id) {
        return toolsRepository.findById(id).orElse(null);
    }

    /**
     * 查询所有工具
     */
    public List<Tools> findAll() {
        return toolsRepository.findAll();
    }
}
