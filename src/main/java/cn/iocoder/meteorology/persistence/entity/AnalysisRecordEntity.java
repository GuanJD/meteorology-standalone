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
 * 分析执行记录。
 */
@Data
@Entity
@Table(name = "analysis_record")
public class AnalysisRecordEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long strategyId;

    @Column(length = 200)
    private String strategyName;

    @Column(length = 50)
    private String modelType;

    /** 0 待执行，1 执行中，2 暂无数据，3 有数据，4 失败 */
    @Column(length = 8)
    private String executeStatus = "0";

    private Integer matchedCount = 0;

    @Column(length = 1500)
    private String excelPath;

    @Lob
    private String message;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

}
