package com.jarod.agentworkroom.service;

import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jarod.agentworkroom.model.Employee;
import com.jarod.agentworkroom.model.Workroom;
import com.jarod.agentworkroom.repository.EmployeeRepository;
import com.jarod.agentworkroom.repository.KnowledgeRepository;
import com.jarod.agentworkroom.repository.McpRepository;
import com.jarod.agentworkroom.repository.SkillRepository;
import com.jarod.agentworkroom.repository.WorkroomRepository;

@Service
public class WorkroomService {

    @Autowired
    private WorkroomRepository workroomRepository;
    @Autowired
    private EmployeeRepository employeeRepository;
    @Autowired
    private KnowledgeRepository knowledgeRepository;
    @Autowired
    private McpRepository mcpRepository;
    @Autowired
    private SkillRepository skillRepository;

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
    			.map(el->el.getId())
    			.collect(Collectors.toList())
    		));
    	workroom.setMcps(mcpRepository.findAllById(
    			workroom.getMcps()
    			.stream()
    			.map(el->el.getId())
    			.collect(Collectors.toList())
    		));
    	workroom.setSkills(skillRepository.findAllById(
    			workroom.getSkills()
    			.stream()
    			.map(el->el.getId())
    			.collect(Collectors.toList())
    		));
    }
    
    /**
     * 新增工作室
     */
    @Transactional
    public Workroom add(Workroom workroom) {
    	toPerstist(workroom);
        return workroomRepository.save(workroom);
    }

    /**
     * 修改工作室
     */
    @Transactional
    public Workroom update(Workroom workroom) {
    	toPerstist(workroom);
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
