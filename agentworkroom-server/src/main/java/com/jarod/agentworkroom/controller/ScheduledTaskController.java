package com.jarod.agentworkroom.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.jarod.agentworkroom.model.ScheduledTask;
import com.jarod.agentworkroom.service.ScheduledTaskService;

@RestController
@RequestMapping("/api/scheduled-task")
public class ScheduledTaskController {

    @Autowired
    private ScheduledTaskService scheduledTaskService;

    /**
     * 新增定时任务
     */
    @PostMapping
    public Object add(@RequestBody ScheduledTask scheduledTask) {
        return scheduledTaskService.add(scheduledTask);
    }

    /**
     * 修改定时任务
     */
    @PutMapping
    public Object update(@RequestBody ScheduledTask scheduledTask) {
        return scheduledTaskService.update(scheduledTask);
    }

    /**
     * 根据ID删除定时任务
     */
    @DeleteMapping("/{id}")
    public Object delete(@PathVariable Long id) {
        scheduledTaskService.deleteById(id);
        return null;
    }

    /**
     * 根据ID查询定时任务
     */
    @GetMapping("/{id}")
    public Object findById(@PathVariable Long id) {
        return scheduledTaskService.findById(id);
    }

    /**
     * 查询所有定时任务
     */
    @GetMapping
    public Object findAll() {
        return scheduledTaskService.findAll();
    }

    /**
     * 根据工作室ID查询定时任务
     */
    @GetMapping("/by-workroom/{workroomId}")
    public Object findByWorkroomId(@PathVariable Long workroomId) {
        return scheduledTaskService.findByWorkroomId(workroomId);
    }

    /**
     * 启用/停用定时任务
     */
    @PutMapping("/{id}/toggle")
    public Object toggle(@PathVariable Long id, @RequestParam boolean enabled) {
        return scheduledTaskService.toggle(id, enabled);
    }

    /**
     * 立即执行一次定时任务
     */
    @PostMapping("/{id}/run")
    public Object runNow(@PathVariable Long id) {
        scheduledTaskService.runNow(id);
        return null;
    }

    /**
     * 查询定时任务执行历史
     */
    @GetMapping("/{id}/history")
    public Object findHistory(@PathVariable Long id) {
        return scheduledTaskService.findHistoryByTaskId(id);
    }

    /**
     * 查询所有执行历史
     */
    @GetMapping("/history/all")
    public Object findAllHistory() {
        return scheduledTaskService.findAllHistory();
    }

    /**
     * 清除指定定时任务的执行历史
     */
    @DeleteMapping("/{id}/history")
    public Object clearHistory(@PathVariable Long id) {
        scheduledTaskService.clearHistoryByTaskId(id);
        return null;
    }
}