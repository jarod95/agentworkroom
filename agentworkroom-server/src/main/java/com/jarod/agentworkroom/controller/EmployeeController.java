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

import com.jarod.agentworkroom.model.Employee;
import com.jarod.agentworkroom.service.EmployeeService;

@RestController
@RequestMapping("/api/employee")
public class EmployeeController {

    @Autowired
    private EmployeeService employeeService;

    /**
     * 新增员工
     */
    @PostMapping
    public Object add(@RequestBody Employee employee) {
        return employeeService.add(employee);
    }

    /**
     * 修改员工
     */
    @PutMapping
    public Object update(@RequestBody Employee employee) {
        return employeeService.update(employee);
    }

    /**
     * 根据ID删除员工
     */
    @DeleteMapping("/{id}")
    public Object delete(@PathVariable Long id) {
        employeeService.deleteById(id);
        return null;
    }

    /**
     * 根据ID查询员工
     */
    @GetMapping("/{id}")
    public Object findById(@PathVariable Long id) {
        return employeeService.findById(id);
    }

    /**
     * 查询所有员工
     */
    @GetMapping
    public Object findAll() {
        return employeeService.findAll();
    }
}
