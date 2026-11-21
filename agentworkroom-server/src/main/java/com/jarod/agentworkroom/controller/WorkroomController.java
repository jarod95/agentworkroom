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

import com.jarod.agentworkroom.model.Workroom;
import com.jarod.agentworkroom.service.WorkroomService;

@RestController
@RequestMapping("/api/workroom")
public class WorkroomController {

    @Autowired
    private WorkroomService workroomService;

    /**
     * 新增工作室
     */
    @PostMapping
    public Object add(@RequestBody Workroom workroom) {
        return workroomService.add(workroom);
    }

    /**
     * 修改工作室
     */
    @PutMapping
    public Object update(@RequestBody Workroom workroom) {
        return workroomService.update(workroom);
    }

    /**
     * 根据ID删除工作室
     */
    @DeleteMapping("/{id}")
    public Object delete(@PathVariable Long id) {
        workroomService.deleteById(id);
        return null;
    }

    /**
     * 根据ID查询工作室
     */
    @GetMapping("/{id}")
    public Object findById(@PathVariable Long id) {
        return workroomService.findById(id);
    }

    /**
     * 查询所有工作室
     */
    @GetMapping
    public Object findAll() {
        return workroomService.findAll();
    }

    /**
     * 根据工作区ID查询所有工作室
     */
    @GetMapping("/by-workspace/{workspaceId}")
    public Object findByWorkspaceId(@PathVariable Long workspaceId) {
        return workroomService.findByWorkspaceId(workspaceId);
    }
}
