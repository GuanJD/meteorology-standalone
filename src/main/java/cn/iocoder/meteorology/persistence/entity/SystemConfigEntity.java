package cn.iocoder.meteorology.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 系统配置（键值对）。
 */
@Data
@Entity
@Table(name = "system_config")
public class SystemConfigEntity {

    @Id
    @Column(length = 100)
    private String configKey;

    @Lob
    private String configValue;

    @Column(length = 300)
    private String description;

    private LocalDateTime updateTime;

}
