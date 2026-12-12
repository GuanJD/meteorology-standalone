package cn.iocoder.meteorology.download.model;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 下载策略（从 DownloadStrategyDTO / DownloadStrategyDO 抽取，去掉数据库与租户字段）。
 */
@Data
public class DownloadStrategy implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String taskName;

    private String modelType;

    private String dataType;

    private String downloadMethod;

    private DownloadConfig downloadConfig;

    private CronInfo cronInfo;

    private String cronExpression;

    /** 状态：0:开启，1：关闭 */
    private String status;

    /** 执行状态：0：执行成功。1：执行失败。2：待执行。3：执行中 */
    private String executeStatus;

    /** 唯一标识 code（md5(dataType + id)） */
    private String code;

    private String misfirePolicy;

    private Integer execNum;

    private LocalDateTime execTime;

    private String operatorName;

    /** 下次执行时间（由服务层计算，仅用于前端展示） */
    private String nextExecTime;

}
