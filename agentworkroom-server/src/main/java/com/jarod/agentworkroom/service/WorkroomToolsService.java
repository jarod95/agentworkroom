package com.jarod.agentworkroom.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jarod.agentworkroom.model.WorkroomTools;
import com.jarod.agentworkroom.repository.WorkroomToolsRepository;

@Service
public class WorkroomToolsService {

    @Autowired
    private WorkroomToolsRepository workroomToolsRepository;

    /**
     * 新增工作室工具关联
     */
    @Transactional
    public WorkroomTools add(WorkroomTools workroomTools) {
        return workroomToolsRepository.save(workroomTools);
    }

    /**
     * 修改工作室工具关联
     */
    @Transactional
    public WorkroomTools update(WorkroomTools workroomTools) {
        return workroomToolsRepository.save(workroomTools);
    }

    /**
     * 根据ID删除工作室工具关联
     */
    @Transactional
    public void deleteById(Long id) {
        workroomToolsRepository.deleteById(id);
    }

    /**
     * 根据ID查询工作室工具关联
     */
    public WorkroomTools findById(Long id) {
        return workroomToolsRepository.findById(id).orElse(null);
    }

    /**
     * 查询所有工作室工具关联
     */
    public List<WorkroomTools> findAll() {
        return workroomToolsRepository.findAll();
    }

    /**
     * 根据工作室ID查询所有关联的工具
     */
    public List<WorkroomTools> findByWorkroomId(Long workroomId) {
        return workroomToolsRepository.findByWorkroomId(workroomId);
    }
}
