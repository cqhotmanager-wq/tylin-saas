package com.tylin.saas.scheduled.task;

import com.tylin.scheduler.service.SimpleSchedulerService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class SimpleTask {

    @Autowired
    private SimpleSchedulerService simpleSchedulerService;

    @PostConstruct
    public void init() {
        log.info("使用简单定时任务初始化完成");
        startSchedule();
        startScheduleAtFixedRate();
    }

    private void startSchedule() {
        simpleSchedulerService.schedule(
                () -> log.info("延迟任务执行: {}", Thread.currentThread().getName()),
                1,
                TimeUnit.SECONDS
        );
        log.info("延迟任务已调度，将在 {} 秒后执行", 1);
    }

    private void startScheduleAtFixedRate() {
        simpleSchedulerService.scheduleAtFixedRate(
                () -> log.info("延迟任务执行: {}", Thread.currentThread().getName()),
                1,
               10,
                TimeUnit.SECONDS
        );
        log.info("延迟任务已调度，将在 {} 秒后执行", 1);
    }

    @PreDestroy
    public void destroy() {
        log.info("简单任务结束");
        simpleSchedulerService.shutdown();
    }
}
