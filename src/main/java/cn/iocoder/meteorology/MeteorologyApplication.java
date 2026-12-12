package cn.iocoder.meteorology;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * 独立气象服务启动类。
 *
 * <p>提供天气预测、气象数据分析、NCEP/ECMWF 数据下载能力，内置 H2 数据库与 Vue3 管理界面。</p>
 */
@SpringBootApplication
@ConfigurationPropertiesScan
public class MeteorologyApplication {

    public static void main(String[] args) {
        SpringApplication.run(MeteorologyApplication.class, args);
    }

}
