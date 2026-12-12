package cn.iocoder.meteorology.support;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.meteorology.download.model.CronInfo;
import cn.iocoder.meteorology.download.model.DownloadConfig;
import cn.iocoder.meteorology.download.model.DownloadStrategy;
import cn.iocoder.meteorology.persistence.entity.DownloadStrategyEntity;
import cn.iocoder.meteorology.download.util.CronUtil;

/**
 * 下载策略实体与模型转换。
 */
public final class DownloadStrategyConverter {

    private DownloadStrategyConverter() {
    }

    public static DownloadStrategy toModel(DownloadStrategyEntity entity) {
        if (entity == null) {
            return null;
        }
        DownloadStrategy model = new DownloadStrategy();
        model.setId(entity.getId());
        model.setTaskName(entity.getTaskName());
        model.setModelType(entity.getModelType());
        model.setDataType(entity.getDataType());
        model.setDownloadMethod(entity.getDownloadMethod());
        model.setDownloadConfig(JsonSupport.toBean(entity.getDownloadConfigJson(), DownloadConfig.class));
        model.setCronInfo(JsonSupport.toBean(entity.getCronInfoJson(), CronInfo.class));
        model.setCronExpression(entity.getCronExpression());
        model.setStatus(entity.getStatus());
        model.setExecuteStatus(entity.getExecuteStatus());
        model.setCode(entity.getCode());
        model.setMisfirePolicy(entity.getMisfirePolicy());
        model.setExecNum(entity.getExecNum());
        model.setExecTime(entity.getExecTime());
        model.setOperatorName(entity.getCreator());
        if (StrUtil.isNotBlank(entity.getCronExpression()) && CronUtil.isValid(entity.getCronExpression())) {
            try {
                model.setNextExecTime(DateUtil.formatDateTime(CronUtil.getNextExecution(entity.getCronExpression())));
            } catch (Exception ignored) {
                // 忽略无效表达式的下一次执行时间
            }
        }
        return model;
    }

    public static void apply(DownloadStrategyEntity entity, DownloadStrategy model) {
        entity.setTaskName(model.getTaskName());
        entity.setModelType(model.getModelType());
        entity.setDataType(StrUtil.blankToDefault(model.getDataType(), "system"));
        entity.setDownloadMethod(StrUtil.blankToDefault(model.getDownloadMethod(), "https"));
        entity.setDownloadConfigJson(JsonSupport.toJson(model.getDownloadConfig()));
        entity.setCronInfoJson(JsonSupport.toJson(model.getCronInfo()));
        String cron = model.getCronExpression();
        if (StrUtil.isBlank(cron) && model.getCronInfo() != null) {
            cron = CronUtil.generateCron(model.getCronInfo());
        }
        entity.setCronExpression(cron);
        if (model.getStatus() != null) {
            entity.setStatus(model.getStatus());
        }
        if (StrUtil.isNotBlank(model.getMisfirePolicy())) {
            entity.setMisfirePolicy(model.getMisfirePolicy());
        }
        if (StrUtil.isNotBlank(model.getOperatorName())) {
            entity.setCreator(model.getOperatorName());
        }
    }

}
