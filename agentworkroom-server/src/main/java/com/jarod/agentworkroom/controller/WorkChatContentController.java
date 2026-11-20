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

import com.jarod.agentworkroom.model.WorkChatContent;
import com.jarod.agentworkroom.service.WorkChatContentService;

@RestController
@RequestMapping("/api/work-chat-content")
public class WorkChatContentController {

    @Autowired
    private WorkChatContentService workChatContentService;

    /**
     * 新增工作聊天内容
     */
    @PostMapping
    public WorkChatContent add(@RequestBody WorkChatContent workChatContent) {
        return workChatContentService.add(workChatContent);
    }

    /**
     * 根据ID删除工作聊天内容
     */
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        workChatContentService.deleteById(id);
    }

    /**
     * 根据ID查询工作聊天内容
     */
    @GetMapping("/{id}")
    public WorkChatContent findById(@PathVariable Long id) {
        return workChatContentService.findById(id);
    }

    /**
     * 根据工作聊天ID查询所有聊天内容
     */
    @GetMapping("/by-chat/{workChatId}")
    public List<WorkChatContent> findByWorkChatId(@PathVariable Long workChatId) {
        return workChatContentService.findByWorkChatId(workChatId);
    }
}
