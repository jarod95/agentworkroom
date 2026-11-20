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

import com.jarod.agentworkroom.model.WorkroomTools;
import com.jarod.agentworkroom.service.WorkroomToolsService;

@RestController
@RequestMapping("/api/workroom-tools")
public class WorkroomToolsController {

    @Autowired
    private WorkroomToolsService workroomToolsService;

    /**
     * 新增工作室工具关联
     */
    @PostMapping
    public WorkroomTools add(@RequestBody WorkroomTools workroomTools) {
        return workroomToolsService.add(workroomTools);
    }

    /**
     * 修改工作室工具关联
     */
    @PutMapping
    public WorkroomTools update(@RequestBody WorkroomTools workroomTools) {
        return workroomToolsService.update(workroomTools);
    }

    /**
     * 根据ID删除工作室工具关联
     */
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        workroomToolsService.deleteById(id);
    }

    /**
     * 根据ID查询工作室工具关联
     */
    @GetMapping("/{id}")
    public WorkroomTools findById(@PathVariable Long id) {
        return workroomToolsService.findById(id);
    }

    /**
     * 查询所有工作室工具关联
     */
    @GetMapping
    public List<WorkroomTools> findAll() {
        return workroomToolsService.findAll();
    }

    /**
     * 根据工作室ID查询所有关联的工具
     */
    @GetMapping("/by-workroom/{workroomId}")
    public List<WorkroomTools> findByWorkroomId(@PathVariable Long workroomId) {
        return workroomToolsService.findByWorkroomId(workroomId);
    }
}
