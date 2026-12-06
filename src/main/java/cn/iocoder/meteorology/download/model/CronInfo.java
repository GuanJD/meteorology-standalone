package cn.iocoder.meteorology.download.model;

import lombok.Data;

import java.io.Serializable;

/**
 * Cron 表达式配置实体。
 */
@Data
public class CronInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 任务类型：0：循环，1：单次，2：表达式 */
    private Integer jobType;

    /** 执行频率：0:每日;1:每周;2:每月 */
    private Integer execFrequency;

    /** 运行规则：0:指定时间;1:重复执行 */
    private Integer ruleType;

    /** 指定时间，格式 HH:mm */
    private String ruleTime;

    /** 重复执行 value */
    private Integer ruleValue;

    /** 重复执行频率单位：分钟 / 小时 */
    private String ruleFuc;

    /** 周 */
    private int[] weeks;

    /** 月 */
    private int[] months;

    /** 月（指定日） */
    private int[] monthDay;

    /** 当月最后一天（如果是当月最后一天传 0） */
    private Integer lastDay;

    /** 单次运行日期，格式 yyyy-MM-dd HH:mm:ss */
    private String date;

    /** Cron 表达式 */
    private String cron;

    /** 计划开始时间 */
    private String startTime;

    /** 计划结束时间 */
    private String endTime;

    /** 结束时间：0/1 永不结束/指定时间 */
    private Integer endType;

    /** 状态：0 正常，1：关闭 */
    private String status;

}
