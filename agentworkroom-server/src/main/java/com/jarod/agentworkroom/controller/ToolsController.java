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

import com.jarod.agentworkroom.model.Tools;
import com.jarod.agentworkroom.service.ToolsService;

@RestController
@RequestMapping("/api/tools")
public class ToolsController {

    @Autowired
    private ToolsService toolsService;

    /**
     * 新增工具
     */
    @PostMapping
    public Object add(@RequestBody Tools tools) {
        return toolsService.add(tools);
    }

    /**
     * 修改工具
     */
    @PutMapping
    public Object update(@RequestBody Tools tools) {
        return toolsService.update(tools);
    }

    /**
     * 根据ID删除工具
     */
    @DeleteMapping("/{id}")
    public Object delete(@PathVariable Long id) {
        toolsService.deleteById(id);
        return null;
    }

    /**
     * 根据ID查询工具
     */
    @GetMapping("/{id}")
    public Object findById(@PathVariable Long id) {
        return toolsService.findById(id);
    }

    /**
     * 查询所有工具
     */
    @GetMapping
    public Object findAll() {
        return toolsService.findAll();
    }
}
