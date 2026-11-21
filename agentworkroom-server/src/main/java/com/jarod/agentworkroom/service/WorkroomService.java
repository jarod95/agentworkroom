package com.jarod.agentworkroom.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jarod.agentworkroom.model.Workroom;
import com.jarod.agentworkroom.repository.WorkroomRepository;

@Service
public class WorkroomService {

    @Autowired
    private WorkroomRepository workroomRepository;

    /**
     * 新增工作室
     */
    @Transactional
    public Workroom add(Workroom workroom) {
        return workroomRepository.save(workroom);
    }

    /**
     * 修改工作室
     */
    @Transactional
    public Workroom update(Workroom workroom) {
        return workroomRepository.save(workroom);
    }

    /**
     * 根据ID删除工作室
     */
    @Transactional
    public void deleteById(Long id) {
    	Workroom workroom=this.findById(id);
    	if (workroom!=null) {
    		workroomRepository.delete(workroom);
    	}
    }

    /**
     * 根据ID查询工作室
     */
    public Workroom findById(Long id) {
        return workroomRepository.findById(id).orElse(null);
    }

    /**
     * 查询所有工作室
     */
    public List<Workroom> findAll() {
        return workroomRepository.findAll();
    }

    /**
     * 根据工作区ID查询所有工作室
     */
    public List<Workroom> findByWorkspaceId(Long workspaceId) {
        return workroomRepository.findByWorkspaceId(workspaceId);
    }
}
