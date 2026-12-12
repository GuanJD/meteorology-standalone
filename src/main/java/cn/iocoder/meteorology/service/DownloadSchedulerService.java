package cn.iocoder.meteorology.service;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.meteorology.download.util.CronUtil;
import cn.iocoder.meteorology.persistence.entity.DownloadStrategyEntity;
import cn.iocoder.meteorology.persistence.repository.DownloadStrategyRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.scheduling.support.CronTrigger;
import org.springframework.stereotype.Service;

import java.time.ZoneId;
import java.util.Date;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledFuture;

/**
 * 下载策略动态调度服务，基于 Spring TaskScheduler + Cron 表达式。
 */
@Service
public class DownloadSchedulerService {

    private static final Logger log = LoggerFactory.getLogger(DownloadSchedulerService.class);

    private static final String STATUS_ENABLED = "0";

    private static final ZoneId ZONE = ZoneId.of("Asia/Shanghai");

    private final TaskScheduler taskScheduler;

    private final DownloadStrategyRepository strategyRepository;

    private final DownloadExecutionService executionService;

    private final Map<Long, ScheduledFuture<?>> futures = new ConcurrentHashMap<>();

    public DownloadSchedulerService(@Qualifier("downloadTaskScheduler") TaskScheduler taskScheduler,
                                    DownloadStrategyRepository strategyRepository,
                                    DownloadExecutionService executionService) {
        this.taskScheduler = taskScheduler;
        this.strategyRepository = strategyRepository;
        this.executionService = executionService;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void initialize() {
        for (DownloadStrategyEntity entity : strategyRepository.findByStatusOrderByIdAsc(STATUS_ENABLED)) {
            reschedule(entity);
        }
    }

    /**
     * 根据策略状态重新安排任务，关闭或无效表达式会取消已有任务。
     */
    public void reschedule(DownloadStrategyEntity entity) {
        cancel(entity.getId());
        if (!STATUS_ENABLED.equals(entity.getStatus()) || StrUtil.isBlank(entity.getCronExpression())) {
            return;
        }
        String cron = entity.getCronExpression();
        if (!CronUtil.isValid(cron)) {
            log.warn("下载策略 {} 的 Cron 表达式无效: {}", entity.getId(), cron);
            return;
        }
        try {
            Date next = CronUtil.getNextExecution(cron);
            if (next == null) {
                log.info("下载策略 {} 没有下一次执行时间，跳过调度", entity.getId());
                return;
            }
            Long id = entity.getId();
            ScheduledFuture<?> future = taskScheduler.schedule(() -> {
                try {
                    log.info("触发定时下载任务, strategyId={}, cron={}", id, cron);
                    executionService.execute(id);
                } catch (Exception e) {
                    log.error("定时下载任务触发失败, strategyId={}", id, e);
                }
            }, new CronTrigger(cron, ZONE));
            if (future != null) {
                futures.put(id, future);
                log.info("下载策略 {} 已调度, cron={}, 下次执行={}", id, cron, DateUtil.formatDateTime(next));
            }
        } catch (Exception e) {
            log.error("调度下载策略失败, strategyId={}, cron={}", entity.getId(), cron, e);
        }
    }

    public void cancel(Long strategyId) {
        ScheduledFuture<?> future = futures.remove(strategyId);
        if (future != null) {
            future.cancel(false);
            log.info("已取消下载策略 {} 的调度", strategyId);
        }
    }

    /**
     * 下次执行时间，用于前端展示。
     */
    public String nextExecution(String cron) {
        if (StrUtil.isBlank(cron) || !CronUtil.isValid(cron)) {
            return null;
        }
        try {
            Date next = CronUtil.getNextExecution(cron);
            return next == null ? null : DateUtil.formatDateTime(next);
        } catch (Exception e) {
            return null;
        }
    }

}
