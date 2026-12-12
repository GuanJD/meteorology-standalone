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
 * 下载策略。
 */
@Data
@Entity
@Table(name = "download_strategy")
public class DownloadStrategyEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String taskName;

    /** NCEP_GFS / NCEP_WAVE / ECMWF_AIFS */
    @Column(length = 50)
    private String modelType;

    /** system / custom */
    @Column(length = 20)
    private String dataType = "system";

    /** https / grib / OpenDAP */
    @Column(length = 20)
    private String downloadMethod = "https";

    @Lob
    private String downloadConfigJson;

    @Lob
    private String cronInfoJson;

    @Column(length = 120)
    private String cronExpression;

    /** 状态：0 开启，1 关闭 */
    @Column(length = 8)
    private String status = "0";

    /** 执行状态：0 成功，1 失败，2 待执行，3 执行中 */
    @Column(length = 8)
    private String executeStatus = "2";

    @Column(length = 64)
    private String code;

    @Column(length = 20)
    private String misfirePolicy = "0";

    private Integer execNum = 0;

    private LocalDateTime execTime;

    private Long lastRecordId;

    @Column(length = 100)
    private String creator;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

}
