package com.jarod.agentworkroom.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jarod.agentworkroom.model.Workspace;
import com.jarod.agentworkroom.repository.WorkspaceRepository;

@Service
public class WorkspaceService {

    @Autowired
    private WorkspaceRepository workspaceRepository;

    /**
     * 新增工作区
     */
    @Transactional
    public Workspace add(Workspace workspace) {
        return workspaceRepository.save(workspace);
    }

    /**
     * 修改工作区
     */
    @Transactional
    public Workspace update(Workspace workspace) {
        return workspaceRepository.save(workspace);
    }

    /**
     * 根据ID删除工作区
     */
    @Transactional
    public void deleteById(Long id) {
        workspaceRepository.deleteById(id);
    }

    /**
     * 根据ID查询工作区
     */
    public Workspace findById(Long id) {
        return workspaceRepository.findById(id).orElse(null);
    }

    /**
     * 查询所有工作区
     */
    public List<Workspace> findAll() {
        return workspaceRepository.findAll();
    }
}
