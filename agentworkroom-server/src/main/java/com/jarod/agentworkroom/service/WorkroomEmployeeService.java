package com.jarod.agentworkroom.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jarod.agentworkroom.model.WorkroomEmployee;
import com.jarod.agentworkroom.repository.WorkroomEmployeeRepository;

@Service
public class WorkroomEmployeeService {

    @Autowired
    private WorkroomEmployeeRepository workroomEmployeeRepository;

    /**
     * 新增工作室员工关联
     */
    @Transactional
    public WorkroomEmployee add(WorkroomEmployee workroomEmployee) {
        return workroomEmployeeRepository.save(workroomEmployee);
    }

    /**
     * 修改工作室员工关联
     */
    @Transactional
    public WorkroomEmployee update(WorkroomEmployee workroomEmployee) {
        return workroomEmployeeRepository.save(workroomEmployee);
    }

    /**
     * 根据ID删除工作室员工关联
     */
    @Transactional
    public void deleteById(Long id) {
        workroomEmployeeRepository.deleteById(id);
    }

    /**
     * 根据ID查询工作室员工关联
     */
    public WorkroomEmployee findById(Long id) {
        return workroomEmployeeRepository.findById(id).orElse(null);
    }

    /**
     * 查询所有工作室员工关联
     */
    public List<WorkroomEmployee> findAll() {
        return workroomEmployeeRepository.findAll();
    }

    /**
     * 根据工作室ID查询所有关联的员工
     */
    public List<WorkroomEmployee> findByWorkroomId(Long workroomId) {
        return workroomEmployeeRepository.findByWorkroomId(workroomId);
    }
}
