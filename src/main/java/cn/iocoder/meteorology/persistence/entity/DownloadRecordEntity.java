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
 * 下载执行记录。
 */
@Data
@Entity
@Table(name = "download_record")
public class DownloadRecordEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long strategyId;

    @Column(length = 200)
    private String strategyName;

    @Column(length = 50)
    private String modelType;

    /** 0 成功，1 失败，2 待执行，3 执行中 */
    @Column(length = 8)
    private String executeStatus = "2";

    private Integer totalFiles = 0;

    private Integer downloadedFiles = 0;

    @Column(length = 1500)
    private String saveDir;

    @Lob
    private String message;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

}
