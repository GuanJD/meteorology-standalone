package cn.iocoder.meteorology.download.util;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.meteorology.download.constant.DownloadConstants;
import cn.iocoder.meteorology.download.model.DownloadStrategy;
import org.quartz.CronScheduleBuilder;
import org.quartz.CronTrigger;
import org.quartz.Job;
import org.quartz.JobBuilder;
import org.quartz.JobDetail;
import org.quartz.JobKey;
import org.quartz.Scheduler;
import org.quartz.SchedulerException;
import org.quartz.TriggerBuilder;
import org.quartz.TriggerKey;

/**
 * Quartz 下载任务调度工具（从原 DownloadScheduleUtil 抽取，去掉了具体 Job 与 DO 依赖）。
 *
 * <p>使用时传入自己的 Quartz Job 实现类，Job 内可通过
 * {@code context.getMergedJobDataMap().get(DownloadConstants.TASK_PROPERTIES)}
 * 获取 {@link DownloadStrategy}。</p>
 */
public final class DownloadScheduleUtil {

    private DownloadScheduleUtil() {
    }

    public static TriggerKey getTriggerKey(Long jobId, String jobGroup) {
        return TriggerKey.triggerKey(DownloadConstants.DOWNLOAD_STRATEGY + jobId, jobGroup);
    }

    public static JobKey getJobKey(Long jobId, String jobGroup) {
        return JobKey.jobKey(DownloadConstants.DOWNLOAD_STRATEGY + jobId, jobGroup);
    }

    public static void createScheduleJob(Scheduler scheduler, DownloadStrategy job,
                                         Class<? extends Job> jobClass) throws SchedulerException {
        Long jobId = job.getId();
        String jobGroup = DownloadConstants.DOWNLOAD_STRATEGY_GROUP;
        JobDetail jobDetail = JobBuilder.newJob(jobClass)
                .withIdentity(getJobKey(jobId, jobGroup))
                .build();

        CronScheduleBuilder cronScheduleBuilder = CronScheduleBuilder.cronSchedule(job.getCronExpression());
        cronScheduleBuilder = handleCronScheduleMisfirePolicy(job, cronScheduleBuilder);

        CronTrigger trigger = TriggerBuilder.newTrigger()
                .withIdentity(getTriggerKey(jobId, jobGroup))
                .withSchedule(cronScheduleBuilder)
                .build();

        jobDetail.getJobDataMap().put(DownloadConstants.TASK_PROPERTIES, job);

        if (scheduler.checkExists(getJobKey(jobId, jobGroup))) {
            scheduler.deleteJob(getJobKey(jobId, jobGroup));
        }
        if (ObjectUtil.isNotNull(CronUtil.getNextExecution(job.getCronExpression()))) {
            scheduler.scheduleJob(jobDetail, trigger);
        }
    }

    public static CronScheduleBuilder handleCronScheduleMisfirePolicy(DownloadStrategy job,
                                                                      CronScheduleBuilder cb) {
        if (StrUtil.isBlank(job.getMisfirePolicy())) {
            job.setMisfirePolicy(DownloadConstants.MISFIRE_DEFAULT);
        }
        switch (job.getMisfirePolicy()) {
            case DownloadConstants.MISFIRE_DEFAULT:
                return cb;
            case DownloadConstants.MISFIRE_IGNORE_MISFIRES:
                return cb.withMisfireHandlingInstructionIgnoreMisfires();
            case DownloadConstants.MISFIRE_FIRE_AND_PROCEED:
                return cb.withMisfireHandlingInstructionFireAndProceed();
            case DownloadConstants.MISFIRE_DO_NOTHING:
                return cb.withMisfireHandlingInstructionDoNothing();
            default:
                throw new IllegalArgumentException("The task misfire policy '" + job.getMisfirePolicy()
                        + "' cannot be used in cron schedule tasks");
        }
    }

    public static void deleteJob(Scheduler scheduler, Long jobId) throws SchedulerException {
        scheduler.deleteJob(getJobKey(jobId, DownloadConstants.DOWNLOAD_STRATEGY_GROUP));
    }

    public static void pauseJob(Scheduler scheduler, Long jobId) throws SchedulerException {
        scheduler.pauseJob(getJobKey(jobId, DownloadConstants.DOWNLOAD_STRATEGY_GROUP));
    }

    public static void resumeJob(Scheduler scheduler, Long jobId) throws SchedulerException {
        scheduler.resumeJob(getJobKey(jobId, DownloadConstants.DOWNLOAD_STRATEGY_GROUP));
    }

    public static void triggerJob(Scheduler scheduler, Long jobId) throws SchedulerException {
        scheduler.triggerJob(getJobKey(jobId, DownloadConstants.DOWNLOAD_STRATEGY_GROUP));
    }

}
