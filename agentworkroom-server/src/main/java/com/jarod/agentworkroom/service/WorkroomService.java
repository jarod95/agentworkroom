package com.jarod.agentworkroom.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import jakarta.transaction.Transactional;

import com.jarod.agentworkroom.model.Workroom;
import com.jarod.agentworkroom.repository.EmployeeRepository;
import com.jarod.agentworkroom.repository.KnowledgeRepository;
import com.jarod.agentworkroom.repository.WorkroomRepository;
import com.jarod.agentworkroom.service.agent.WorkChatManagerService;

@Service
public class WorkroomService {

    @Autowired
    private WorkroomRepository workroomRepository;
    @Autowired
    private EmployeeRepository employeeRepository;
    @Autowired
    private KnowledgeRepository knowledgeRepository;
    @Autowired
    private WorkChatManagerService workChatManagerService;

    /**
     * 转换为perstist
     */
    public void toPerstist(Workroom workroom) {
    	workroom.setEmployes(employeeRepository.findAllById(
    			workroom.getEmployes()
    			.stream()
    			.map(el->el.getId())
    			.collect(Collectors.toList())
    		));
    	workroom.setKnowledges(knowledgeRepository.findAllById(
    			workroom.getKnowledges()
    			.stream()
    			.map(kn->kn.getId())
    			.collect(Collectors.toList())
    		));
    }
    
    /**
     * 新增工作室
     */
    @Transactional(rollbackOn=Throwable.class)
    public Workroom add(Workroom workroom) {
    	toPerstist(workroom);
        return workroomRepository.save(workroom);
    }

    /**
     * 修改工作室
     */
    @Transactional(rollbackOn=Throwable.class)
    public Workroom update(Workroom workroom) {
    	toPerstist(workroom);
        workroom=workroomRepository.save(workroom);
        workChatManagerService.removeAgent(workroom.getId());
        return workroom;
    }

    /**
     * 根据ID删除工作室
     */
    @Transactional(rollbackOn=Throwable.class)
    public void deleteById(Long id) {
    	Workroom workroom=this.findById(id);
    	if (workroom!=null) {
    		workroomRepository.delete(workroom);
            workChatManagerService.removeAgent(id);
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
