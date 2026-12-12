package cn.iocoder.meteorology.config;

import cn.iocoder.meteorology.common.config.MeteorologyConfig;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * 将 Spring 配置写入核心模块的静态配置 {@link MeteorologyConfig}。
 */
@Component
public class MeteorologyConfigInitializer {

    private static final Logger log = LoggerFactory.getLogger(MeteorologyConfigInitializer.class);

    private final MeteorologyProperties properties;

    public MeteorologyConfigInitializer(MeteorologyProperties properties) {
        this.properties = properties;
    }

    @PostConstruct
    public void init() {
        MeteorologyConfig.setAutoCreateDirectory(properties.isAutoCreateDirectory());
        if (properties.getProfile() != null && !properties.getProfile().isEmpty()) {
            MeteorologyConfig.setProfile(properties.getProfile());
        }
        if (properties.getNcepPath() != null && !properties.getNcepPath().isEmpty()) {
            MeteorologyConfig.setNcepPath(properties.getNcepPath());
        }
        if (properties.getEcmwfPath() != null && !properties.getEcmwfPath().isEmpty()) {
            MeteorologyConfig.setEcmwfPath(properties.getEcmwfPath());
        }
        if (properties.getUploadPath() != null && !properties.getUploadPath().isEmpty()) {
            MeteorologyConfig.setUploadPath(properties.getUploadPath());
        }
        MeteorologyConfig.setThreddsHost(properties.getThreddsHost());
        log.info("气象服务配置初始化完成: profile={}, ncepPath={}, ecmwfPath={}, uploadPath={}, threddsHost={}",
                MeteorologyConfig.getProfile(), MeteorologyConfig.getNcepPath(),
                MeteorologyConfig.getEcmwfPath(), MeteorologyConfig.getUploadPath(),
                MeteorologyConfig.getThreddsHost());
    }

}
