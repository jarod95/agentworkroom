package com.jarod.agentworkroom.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.jarod.agentworkroom.annotation.ResponseRaw;
import com.jarod.agentworkroom.bean.agentscope.ConfirmResult;
import com.jarod.agentworkroom.model.WorkChatContent;
import com.jarod.agentworkroom.service.WorkChatContentService;
import com.jarod.agentworkroom.service.WorkChatService;
import com.jarod.agentworkroom.service.agent.WorkChatManagerService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api/work-chat-content")
public class WorkChatContentController {

    @Autowired
    private WorkChatContentService workChatContentService;
    @Autowired
    private WorkChatService workChatService;
    @Autowired
    private WorkChatManagerService workChatManagerService;

    /**
     * 新增工作聊天内容
     */
    @PostMapping
    public Object add(@RequestBody WorkChatContent workChatContent) {
        return workChatContentService.addUser(workChatContent);
    }

    /**
     * 根据ID删除工作聊天内容
     */
    @DeleteMapping("/{id}")
    public Object delete(@PathVariable Long id) {
        workChatContentService.deleteById(id);
        return null;
    }

    /**
     * 根据ID查询工作聊天内容
     */
    @GetMapping("/{id}")
    public Object findById(@PathVariable Long id) {
        return workChatContentService.findById(id);
    }

    /**
     * 根据工作聊天ID查询所有聊天内容
     */
    @GetMapping("/by-chat/{workChatId}")
    public Object findByWorkChatId(@PathVariable Long workChatId) {
        return workChatContentService.findByWorkChatId(workChatId);
    }
    
    /**
     * 根据工作聊天内容ID查询聊天内容（回复）
     */
    @GetMapping("/by-chat-answer/{workChatContentId}")
    public Object findByAnswerWorkChatContentId(@PathVariable Long workChatContentId) {
        return workChatContentService.findByAnswerWorkChatContentId(workChatContentId);
    }


    /**
     * 根据工作聊天内容IDh回复聊天内容
     */
    @ResponseRaw
    @RequestMapping("/reply/{id}")
    public Object reply(@PathVariable Long id) {
    	return workChatContentService.reply(id);
    }

    /**
     * 根据工作聊天内容ID查询聊天内容（回复）
     */
    @ResponseRaw
    @PostMapping("/by-chat-answer/confirm/{workChatContentId}")
    public Object confirmByAnswerWorkChatContentId(@PathVariable Long workChatContentId,@RequestBody ConfirmResult result) {
        return workChatContentService.confirmByAnswerWorkChatContentId(workChatContentId,result.isApprove());
    }
}
