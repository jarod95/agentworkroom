package com.jarod.agentworkroom.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.jarod.agentworkroom.model.ScheduledTask;
import com.jarod.agentworkroom.model.ScheduledTaskHistory;
import com.jarod.agentworkroom.model.WorkChat;
import com.jarod.agentworkroom.model.WorkChatContent;
import com.jarod.agentworkroom.repository.ScheduledTaskHistoryRepository;
import com.jarod.agentworkroom.repository.ScheduledTaskRepository;

import lombok.extern.slf4j.Slf4j;

/**
 * 定时任务执行器
 *
 * 任务触发时：
 * 1. 创建执行历史记录
 * 2. 创建一个新的工作聊天（WorkChat），任务内容作为首条用户消息
 * 3. 异步触发智能体回复（复用工作聊天的SSE对话链路）
 * 4. 执行完成/失败后更新历史记录，并记录产生的workChatId（可点击进入对话模式继续）
 */
@Slf4j
@Service
public class ScheduledTaskExecutor {

    @Autowired
    private ScheduledTaskRepository scheduledTaskRepository;
    @Autowired
    private ScheduledTaskHistoryRepository scheduledTaskHistoryRepository;
    @Autowired
    private WorkChatService workChatService;
    @Autowired
    private WorkChatContentService workChatContentService;

    /** 防止同一任务并发执行 */
    private final AtomicBoolean running = new AtomicBoolean(false);

    /**
     * 执行定时任务（按ID，重新加载最新配置）
     */
    public void execute(Long taskId) {
        ScheduledTask scheduledTask = scheduledTaskRepository.findById(taskId).orElse(null);
        if (scheduledTask == null) {
            log.warn("scheduled task not found, taskId=" + taskId);
            return;
        }
        execute(scheduledTask);
    }

    /**
     * 执行定时任务
     */
    public void execute(ScheduledTask scheduledTask) {
        if (!running.compareAndSet(false, true)) {
            log.warn("scheduled task is running, skip, taskId=" + scheduledTask.getId());
            return;
        }
        ScheduledTaskHistory history = new ScheduledTaskHistory();
        history.setTaskId(scheduledTask.getId());
        history.setStatus(ScheduledTaskService.STATUS_RUNNING);
        history.setStartedAt(LocalDateTime.now());
        history = scheduledTaskHistoryRepository.save(history);
        try {
            // 1. 创建执行历史对应的工作聊天（任务内容作为首条用户消息）
            WorkChat workChat = new WorkChat();
            workChat.setType(2);
            workChat.setName(truncate(scheduledTask.getName(), 60));
            workChat.setWorkroomId(scheduledTask.getWorkroomId());
            workChat.setContent(scheduledTask.getTaskContent());
            workChat = workChatService.add(workChat);

            // 2. 更新历史记录
            history.setWorkChatId(workChat.getId());
            history = scheduledTaskHistoryRepository.save(history);

            // 3. 更新任务执行时间
            scheduledTask.setLastExecAt(LocalDateTime.now());
            scheduledTaskRepository.save(scheduledTask);

            // 4. 异步触发智能体执行任务内容
            final Long workChatId = workChat.getId();
            final Long historyId = history.getId();
            Thread thread = new Thread(() -> {
                try {
                    List<WorkChatContent> contents = workChatContentService.findByWorkChatId(workChatId);
                    if (contents != null && contents.size() > 0) {
                        WorkChatContent first = contents.get(0);
                        workChatContentService.reply(first.getId()).subscribe(
                                event -> { },
                                error -> {
                                    log.error("scheduled task execute error, taskId=" + scheduledTask.getId(), error);
                                    finishHistory(historyId, ScheduledTaskService.STATUS_FAILED,
                                            error.getLocalizedMessage());
                                },
                                () -> finishHistory(historyId, ScheduledTaskService.STATUS_SUCCESS, null)
                        );
                    }
                } catch (Throwable t) {
                    log.error("scheduled task execute error, taskId=" + scheduledTask.getId(), t);
                    finishHistory(historyId, ScheduledTaskService.STATUS_FAILED, t.getMessage());
                }
            }, "scheduled-task-exec-" + scheduledTask.getId());
            thread.setDaemon(true);
            thread.start();
        } catch (Throwable t) {
            log.error("scheduled task execute error, taskId=" + scheduledTask.getId(), t);
            finishHistory(history.getId(), ScheduledTaskService.STATUS_FAILED, t.getMessage());
            running.set(false);
        }
    }

    /**
     * 完成执行历史（异步回调）
     */
    private synchronized void finishHistory(Long historyId, String status, String errorMsg) {
        try {
            scheduledTaskHistoryRepository.findById(historyId).ifPresent(history -> {
                history.setStatus(status);
                history.setFinishedAt(LocalDateTime.now());
                history.setErrorMsg(errorMsg);
                scheduledTaskHistoryRepository.save(history);
            });
        } finally {
            running.set(false);
        }
    }

    private String truncate(String text, int maxLength) {
        if (text == null) {
            return null;
        }
        if (text.length() > maxLength) {
            return text.substring(0, maxLength);
        }
        return text;
    }
}