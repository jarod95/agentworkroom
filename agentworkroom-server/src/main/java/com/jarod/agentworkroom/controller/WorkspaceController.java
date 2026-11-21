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

import com.jarod.agentworkroom.model.Workspace;
import com.jarod.agentworkroom.service.WorkspaceService;

@RestController
@RequestMapping("/api/workspace")
public class WorkspaceController {

    @Autowired
    private WorkspaceService workspaceService;

    /**
     * 新增工作区
     */
    @PostMapping
    public Object add(@RequestBody Workspace workspace) {
        return workspaceService.add(workspace);
    }

    /**
     * 修改工作区
     */
    @PutMapping
    public Object update(@RequestBody Workspace workspace) {
        return workspaceService.update(workspace);
    }

    /**
     * 根据ID删除工作区
     */
    @DeleteMapping("/{id}")
    public Object delete(@PathVariable Long id) {
        workspaceService.deleteById(id);
        return null;
    }

    /**
     * 根据ID查询工作区
     */
    @GetMapping("/{id}")
    public Object findById(@PathVariable Long id) {
        return workspaceService.findById(id);
    }

    /**
     * 查询所有工作区
     */
    @GetMapping
    public Object findAll() {
        return workspaceService.findAll();
    }
}
