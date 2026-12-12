package cn.iocoder.meteorology.analysis.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

/**
 * 分析策略（从 AnalysisStrategyDTO / AnalysisStrategyDO 抽取，去掉分页、数据库与日志注解）。
 */
@Data
public class AnalysisStrategy implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String strategyName;

    private String modelType;

    private String modelName;

    private SubRegion subRegion;

    private List<FilterRule> filterRuleList;

    private List<Date> filterTime;

    /** 状态：0：开启，1：关闭 */
    private String status;

    /** 执行状态：0：待执行，1：执行中，2：暂无数据，3：有数据 */
    private String executeStatus;

    private String reportPath;

    private Boolean executeNow;

    private String creator;

    private LocalDateTime createTime;

    /** 序列化后的过滤规则 JSON */
    @JsonIgnore
    private String filterRuleJson;

    /** 序列化后的区域 JSON */
    @JsonIgnore
    private String subRegionJson;

    /** 序列化后的过滤时间 JSON */
    @JsonIgnore
    private String filterTimeJson;

}
