package cn.iocoder.meteorology.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 分析策略。
 */
@Data
@Entity
@Table(name = "analysis_strategy")
public class AnalysisStrategyEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String strategyName;

    @Column(length = 50)
    private String modelType;

    @Column(length = 100)
    private String modelName;

    /** 状态：0 开启，1 关闭 */
    @Column(length = 8)
    private String status = "0";

    /** 执行状态：0 待执行，1 执行中，2 暂无数据，3 有数据 */
    @Column(length = 8)
    private String executeStatus = "0";

    @Lob
    private String filterRuleJson;

    @Lob
    private String subRegionJson;

    @Lob
    private String filterTimeJson;

    @Column(length = 1000)
    private String reportPath;

    private Long lastRecordId;

    @Column(length = 100)
    private String creator;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

}
