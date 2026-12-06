package com.jarod.agentworkroom.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.jarod.agentworkroom.model.WorkChat;
import com.jarod.agentworkroom.service.WorkChatService;

@RestController
@RequestMapping("/api/work-chat")
public class WorkChatController {

    @Autowired
    private WorkChatService workChatService;

    /**
     * 新增工作聊天
     */
    @PostMapping
    public Object add(@RequestBody WorkChat workChat) {
    	workChat.setType(1);
        return workChatService.add(workChat);
    }

    /**
     * 根据ID删除工作聊天（级联删除聊天内容）
     */
    @DeleteMapping("/{id}")
    public Object delete(@PathVariable Long id) {
        workChatService.deleteById(id);
        return null;
    }

    /**
     * 根据ID查询工作聊天
     */
    @GetMapping("/{id}")
    public Object findById(@PathVariable Long id) {
        return workChatService.findById(id);
    }

    /**
     * 查询所有工作聊天
     */
    @GetMapping
    public Object findAll() {
        return workChatService.findAll();
    }

    /**
     * 查询10个工作聊天
     */
    @GetMapping("/top10")
    public Object findTop10() {
        return workChatService.findTop10();
    }

    /**
     * 根据工作室ID查询所有工作聊天
     */
    @GetMapping("/by-workroom/{workroomId}")
    public Object findByWorkroomId(@PathVariable Long workroomId) {
        return workChatService.findByWorkroomId(workroomId);
    }
}
