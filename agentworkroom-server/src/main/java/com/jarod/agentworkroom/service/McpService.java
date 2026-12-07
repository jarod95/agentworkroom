package com.jarod.agentworkroom.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import jakarta.transaction.Transactional;

import com.jarod.agentworkroom.model.Mcp;
import com.jarod.agentworkroom.repository.McpRepository;

@Service
public class McpService {

    @Autowired
    private McpRepository mcpRepository;

    /**
     * 新增MCP
     */
    @Transactional(rollbackOn=Throwable.class)
    public Mcp add(Mcp mcp) {
        return mcpRepository.save(mcp);
    }

    /**
     * 修改MCP
     */
    @Transactional(rollbackOn=Throwable.class)
    public Mcp update(Mcp mcp) {
        return mcpRepository.save(mcp);
    }

    /**
     * 根据ID删除MCP
     */
    @Transactional(rollbackOn=Throwable.class)
    public void deleteById(Long id) {
        mcpRepository.deleteById(id);
    }

    /**
     * 根据ID查询MCP
     */
    public Mcp findById(Long id) {
        return mcpRepository.findById(id).orElse(null);
    }

    /**
     * 查询所有MCP
     */
    public List<Mcp> findAll() {
        return mcpRepository.findAll();
    }
}
