package com.jarod.agentworkroom.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.jarod.agentworkroom.model.Mcp;
import com.jarod.agentworkroom.service.McpService;

@RestController
@RequestMapping("/api/mcp")
public class McpController {

    @Autowired
    private McpService mcpService;

    /**
     * 新增MCP
     */
    @PostMapping
    public Object add(@RequestBody Mcp mcp) {
        return mcpService.add(mcp);
    }

    /**
     * 修改MCP
     */
    @PutMapping
    public Object update(@RequestBody Mcp mcp) {
        return mcpService.update(mcp);
    }

    /**
     * 根据ID删除MCP
     */
    @DeleteMapping("/{id}")
    public Object delete(@PathVariable Long id) {
        mcpService.deleteById(id);
        return null;
    }

    /**
     * 根据ID查询MCP
     */
    @GetMapping("/{id}")
    public Object findById(@PathVariable Long id) {
        return mcpService.findById(id);
    }

    /**
     * 查询所有MCP
     */
    @GetMapping
    public Object findAll() {
        return mcpService.findAll();
    }
}
