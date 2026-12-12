package cn.iocoder.meteorology.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 气象服务配置属性。
 */
@Data
@ConfigurationProperties(prefix = "meteorology")
public class MeteorologyProperties {

    /** 气象数据根目录 */
    private String profile;

    /** NCEP 数据目录 */
    private String ncepPath;

    /** ECMWF 数据目录 */
    private String ecmwfPath;

    /** 分析报告 / 上传文件目录 */
    private String uploadPath;

    /** THREDDS 服务地址 */
    private String threddsHost = "";

    /** 目录不存在时是否自动创建 */
    private boolean autoCreateDirectory = true;

    /** 异步任务线程数 */
    private int asyncPoolSize = 8;

    /** 下载并发线程数（0 表示使用内置默认值） */
    private int downloadConcurrency = 0;

}
