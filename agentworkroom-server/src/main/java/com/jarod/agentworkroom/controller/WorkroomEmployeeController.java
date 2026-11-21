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

import com.jarod.agentworkroom.model.WorkroomEmployee;
import com.jarod.agentworkroom.service.WorkroomEmployeeService;

@RestController
@RequestMapping("/api/workroom-employee")
public class WorkroomEmployeeController {

    @Autowired
    private WorkroomEmployeeService workroomEmployeeService;

    /**
     * 新增工作室员工关联
     */
    @PostMapping
    public Object add(@RequestBody WorkroomEmployee workroomEmployee) {
        return workroomEmployeeService.add(workroomEmployee);
    }

    /**
     * 修改工作室员工关联
     */
    @PutMapping
    public Object update(@RequestBody WorkroomEmployee workroomEmployee) {
        return workroomEmployeeService.update(workroomEmployee);
    }

    /**
     * 根据ID删除工作室员工关联
     */
    @DeleteMapping("/{id}")
    public Object delete(@PathVariable Long id) {
        workroomEmployeeService.deleteById(id);
        return null;
    }

    /**
     * 根据ID查询工作室员工关联
     */
    @GetMapping("/{id}")
    public Object findById(@PathVariable Long id) {
        return workroomEmployeeService.findById(id);
    }

    /**
     * 查询所有工作室员工关联
     */
    @GetMapping
    public Object findAll() {
        return workroomEmployeeService.findAll();
    }

    /**
     * 根据工作室ID查询所有关联的员工
     */
    @GetMapping("/by-workroom/{workroomId}")
    public Object findByWorkroomId(@PathVariable Long workroomId) {
        return workroomEmployeeService.findByWorkroomId(workroomId);
    }
}
