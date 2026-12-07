package com.jarod.agentworkroom.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import jakarta.transaction.Transactional;

import com.jarod.agentworkroom.model.Employee;
import com.jarod.agentworkroom.repository.EmployeeRepository;

@Service
public class EmployeeService {

    @Autowired
    private EmployeeRepository employeeRepository;

    /**
     * 新增员工
     */
    @Transactional(rollbackOn=Throwable.class)
    public Employee add(Employee employee) {
        return employeeRepository.save(employee);
    }

    /**
     * 修改员工
     */
    @Transactional(rollbackOn=Throwable.class)
    public Employee update(Employee employee) {
        return employeeRepository.save(employee);
    }

    /**
     * 根据ID删除员工
     */
    @Transactional(rollbackOn=Throwable.class)
    public void deleteById(Long id) {
        employeeRepository.deleteById(id);
    }

    /**
     * 根据ID查询员工
     */
    public Employee findById(Long id) {
        return employeeRepository.findById(id).orElse(null);
    }

    /**
     * 查询所有员工
     */
    public List<Employee> findAll() {
        return employeeRepository.findAll();
    }
}
