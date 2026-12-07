package com.jarod.agentworkroom.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import jakarta.transaction.Transactional;

import com.jarod.agentworkroom.model.Workspace;
import com.jarod.agentworkroom.repository.McpRepository;
import com.jarod.agentworkroom.repository.SkillRepository;
import com.jarod.agentworkroom.repository.WorkspaceRepository;

@Service
public class WorkspaceService {

    @Autowired
    private WorkspaceRepository workspaceRepository;
    @Autowired
    private McpRepository mcpRepository;
    @Autowired
    private SkillRepository skillRepository;

    /**
     * 转换为perstist
     */
    public void toPerstist(Workspace workspace) {
    	workspace.setMcps(mcpRepository.findAllById(
    			workspace.getMcps()
    			.stream()
    			.map(el->el.getId())
    			.collect(Collectors.toList())
    		));
    	workspace.setSkills(skillRepository.findAllById(
    			workspace.getSkills()
    			.stream()
    			.map(el->el.getId())
    			.collect(Collectors.toList())
    		));
    }

    /**
     * 新增工作区
     */
    @Transactional(rollbackOn=Throwable.class)
    public Workspace add(Workspace workspace) {
    	toPerstist(workspace);
        return workspaceRepository.save(workspace);
    }

    /**
     * 修改工作区
     */
    @Transactional(rollbackOn=Throwable.class)
    public Workspace update(Workspace workspace) {
    	toPerstist(workspace);
        return workspaceRepository.save(workspace);
    }

    /**
     * 根据ID删除工作区
     */
    @Transactional(rollbackOn=Throwable.class)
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
