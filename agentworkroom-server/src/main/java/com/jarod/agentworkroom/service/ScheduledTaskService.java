package com.jarod.agentworkroom.service;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ConcurrentHashMap;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.scheduling.support.CronTrigger;
import org.springframework.stereotype.Service;
import jakarta.transaction.Transactional;

import com.jarod.agentworkroom.model.ScheduledTask;
import com.jarod.agentworkroom.model.ScheduledTaskHistory;
import com.jarod.agentworkroom.repository.ScheduledTaskHistoryRepository;
import com.jarod.agentworkroom.repository.ScheduledTaskRepository;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class ScheduledTaskService {

    public static final String TIME_TYPE_CRON = "CRON";
    public static final String TIME_TYPE_INTERVAL = "INTERVAL";
    public static final String TIME_TYPE_ONE_TIME = "ONE_TIME";

    public static final String STATUS_RUNNING = "RUNNING";
    public static final String STATUS_SUCCESS = "SUCCESS";
    public static final String STATUS_FAILED = "FAILED";

    private static final DateTimeFormatter ONE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Autowired
    private ScheduledTaskRepository scheduledTaskRepository;
    @Autowired
    private ScheduledTaskHistoryRepository scheduledTaskHistoryRepository;
    @Autowired
    private ScheduledTaskExecutor scheduledTaskExecutor;

    /** 任务ID -> 调度Future */
    private final ConcurrentHashMap<Long, ScheduledFuture<?>> futureMap = new ConcurrentHashMap<>();

    /** 调度器（懒加载） */
    private volatile ThreadPoolTaskScheduler taskScheduler;

    private ThreadPoolTaskScheduler getScheduler() {
        if (taskScheduler == null) {
            synchronized (this) {
                if (taskScheduler == null) {
                    ThreadPoolTaskScheduler scheduler = new ThreadPoolTaskScheduler();
                    scheduler.setPoolSize(4);
                    scheduler.setThreadNamePrefix("scheduled-task-");
                    scheduler.setRemoveOnCancelPolicy(true);
                    scheduler.initialize();
                    taskScheduler = scheduler;
                }
            }
        }
        return taskScheduler;
    }

    /**
     * 新增定时任务
     */
    @Transactional(rollbackOn=Throwable.class)
    public ScheduledTask add(ScheduledTask scheduledTask) {
        validate(scheduledTask);
        scheduledTask.setCreatedAt(LocalDateTime.now());
        scheduledTask.setLastExecAt(null);
        scheduledTask.setNextExecAt(null);
        scheduledTask = scheduledTaskRepository.save(scheduledTask);
        reschedule(scheduledTask);
        return scheduledTask;
    }

    /**
     * 修改定时任务
     */
    @Transactional(rollbackOn=Throwable.class)
    public ScheduledTask update(ScheduledTask scheduledTask) {
        validate(scheduledTask);
        ScheduledTask exist = scheduledTaskRepository.findById(scheduledTask.getId())
                .orElseThrow(() -> new RuntimeException("定时任务不存在：" + scheduledTask.getId()));
        exist.setName(scheduledTask.getName());
        exist.setWorkroomId(scheduledTask.getWorkroomId());
        exist.setTaskContent(scheduledTask.getTaskContent());
        exist.setTimeType(scheduledTask.getTimeType());
        exist.setTimeConfig(scheduledTask.getTimeConfig());
        exist.setEnabled(scheduledTask.isEnabled());
        exist = scheduledTaskRepository.save(exist);
        reschedule(exist);
        return exist;
    }

    /**
     * 根据ID删除定时任务
     */
    @Transactional(rollbackOn=Throwable.class)
    public void deleteById(Long id) {
        cancel(id);
        scheduledTaskHistoryRepository.findByTaskIdOrderByIdDesc(id)
                .forEach(history -> scheduledTaskHistoryRepository.delete(history));
        scheduledTaskRepository.deleteById(id);
    }

    /**
     * 根据ID查询定时任务
     */
    public ScheduledTask findById(Long id) {
        return scheduledTaskRepository.findById(id).orElse(null);
    }

    /**
     * 查询所有定时任务
     */
    public List<ScheduledTask> findAll() {
        return scheduledTaskRepository.findAllByOrderByIdDesc();
    }

    /**
     * 根据工作室ID查询定时任务
     */
    public List<ScheduledTask> findByWorkroomId(Long workroomId) {
        return scheduledTaskRepository.findByWorkroomId(workroomId);
    }

    /**
     * 启用/停用定时任务
     */
    @Transactional(rollbackOn=Throwable.class)
    public ScheduledTask toggle(Long id, boolean enabled) {
        ScheduledTask scheduledTask = scheduledTaskRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("定时任务不存在：" + id));
        scheduledTask.setEnabled(enabled);
        scheduledTask = scheduledTaskRepository.save(scheduledTask);
        reschedule(scheduledTask);
        return scheduledTask;
    }

    /**
     * 立即执行一次定时任务
     */
    public void runNow(Long id) {
        ScheduledTask scheduledTask = scheduledTaskRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("定时任务不存在：" + id));
        scheduledTaskExecutor.execute(scheduledTask);
    }

    /**
     * 查询定时任务执行历史
     */
    public List<ScheduledTaskHistory> findHistoryByTaskId(Long taskId) {
        return scheduledTaskHistoryRepository.findByTaskIdOrderByIdDesc(taskId);
    }

    /**
     * 查询所有执行历史
     */
    public List<ScheduledTaskHistory> findAllHistory() {
        return scheduledTaskHistoryRepository.findAllByOrderByIdDesc();
    }

    /**
     * 清除指定定时任务的执行历史
     */
    @Transactional(rollbackOn=Throwable.class)
    public void clearHistoryByTaskId(Long taskId) {
        scheduledTaskHistoryRepository.findByTaskIdOrderByIdDesc(taskId)
                .forEach(history -> scheduledTaskHistoryRepository.delete(history));
    }

    /**
     * 应用启动后恢复所有启用的任务调度
     */
    public void initSchedules() {
        List<ScheduledTask> list = scheduledTaskRepository.findByEnabledTrue();
        for (ScheduledTask scheduledTask : list) {
            try {
                reschedule(scheduledTask);
            } catch (Throwable t) {
                log.error("init schedule error, taskId=" + scheduledTask.getId(), t);
            }
        }
        log.info("scheduled task init finished, enabled tasks: " + list.size());
    }

    /**
     * 重新调度任务（先取消旧调度，再按新配置调度）
     */
    private void reschedule(ScheduledTask scheduledTask) {
        cancel(scheduledTask.getId());
        if (!scheduledTask.isEnabled()) {
            return;
        }
        try {
            ScheduledFuture<?> future;
            if (TIME_TYPE_CRON.equals(scheduledTask.getTimeType())) {
                future = getScheduler().schedule(
                        () -> scheduledTaskExecutor.execute(scheduledTask.getId()),
                        new CronTrigger(scheduledTask.getTimeConfig()));
            } else if (TIME_TYPE_INTERVAL.equals(scheduledTask.getTimeType())) {
                long intervalSeconds = Long.parseLong(scheduledTask.getTimeConfig().trim());
                if (intervalSeconds <= 0) {
                    throw new IllegalArgumentException("间隔秒数必须大于0");
                }
                future = getScheduler().scheduleWithFixedDelay(
                        () -> scheduledTaskExecutor.execute(scheduledTask.getId()),
                        Duration.ofSeconds(intervalSeconds));
            } else if (TIME_TYPE_ONE_TIME.equals(scheduledTask.getTimeType())) {
                LocalDateTime execAt = LocalDateTime.parse(scheduledTask.getTimeConfig().trim(), ONE_TIME_FORMATTER);
                if (execAt.isAfter(LocalDateTime.now())) {
                    future = getScheduler().schedule(
                            () -> scheduledTaskExecutor.execute(scheduledTask.getId()), Instant.from(execAt));
                } else {
                    future = null;
                }
            } else {
                throw new IllegalArgumentException("未知的时间类型：" + scheduledTask.getTimeType());
            }
            if (future != null) {
                futureMap.put(scheduledTask.getId(), future);
            }
        } catch (Throwable t) {
            log.error("reschedule error, taskId=" + scheduledTask.getId(), t);
            throw new RuntimeException("时间设定无效：" + t.getMessage());
        }
    }

    /**
     * 取消任务调度
     */
    private void cancel(Long taskId) {
        ScheduledFuture<?> future = futureMap.remove(taskId);
        if (future != null) {
            future.cancel(false);
        }
    }

    /**
     * 校验任务参数
     */
    private void validate(ScheduledTask scheduledTask) {
        if (StringUtils.isBlank(scheduledTask.getName())) {
            throw new RuntimeException("任务名称不能为空");
        }
        if (scheduledTask.getWorkroomId() == null) {
            throw new RuntimeException("workroomId不能为空");
        }
        if (StringUtils.isBlank(scheduledTask.getTaskContent())) {
            throw new RuntimeException("任务内容不能为空");
        }
        if (StringUtils.isBlank(scheduledTask.getTimeType())) {
            throw new RuntimeException("时间类型不能为空");
        }
        if (StringUtils.isBlank(scheduledTask.getTimeConfig())) {
            throw new RuntimeException("时间设定不能为空");
        }
        if (TIME_TYPE_CRON.equals(scheduledTask.getTimeType())) {
            // 校验cron表达式合法性
            new CronTrigger(scheduledTask.getTimeConfig().trim());
        } else if (TIME_TYPE_INTERVAL.equals(scheduledTask.getTimeType())) {
            long intervalSeconds = Long.parseLong(scheduledTask.getTimeConfig().trim());
            if (intervalSeconds <= 0) {
                throw new RuntimeException("间隔秒数必须大于0");
            }
        } else if (TIME_TYPE_ONE_TIME.equals(scheduledTask.getTimeType())) {
            LocalDateTime.parse(scheduledTask.getTimeConfig().trim(), ONE_TIME_FORMATTER);
        } else {
            throw new RuntimeException("未知的时间类型：" + scheduledTask.getTimeType());
        }
    }
}