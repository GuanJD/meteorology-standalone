package cn.iocoder.meteorology.service;

import cn.iocoder.meteorology.common.config.MeteorologyConfig;
import cn.iocoder.meteorology.config.MeteorologyProperties;
import cn.iocoder.meteorology.persistence.entity.SystemConfigEntity;
import cn.iocoder.meteorology.persistence.repository.SystemConfigRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 系统配置服务：配置持久化在 H2，启动时加载并应用到核心模块静态配置。
 */
@Service
public class ConfigService {

    private static final Logger log = LoggerFactory.getLogger(ConfigService.class);

    public static final String KEY_PROFILE = "meteorology.profile";
    public static final String KEY_NCEP_PATH = "meteorology.ncep-path";
    public static final String KEY_ECMWF_PATH = "meteorology.ecmwf-path";
    public static final String KEY_UPLOAD_PATH = "meteorology.upload-path";
    public static final String KEY_THREDDS_HOST = "meteorology.thredds-host";
    public static final String KEY_AUTO_CREATE_DIR = "meteorology.auto-create-directory";

    private final SystemConfigRepository repository;

    private final MeteorologyProperties properties;

    public ConfigService(SystemConfigRepository repository, MeteorologyProperties properties) {
        this.repository = repository;
        this.properties = properties;
    }

    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void loadOnStartup() {
        seedIfAbsent(KEY_PROFILE, properties.getProfile() != null ? properties.getProfile() : MeteorologyConfig.getProfile(),
                "气象数据根目录");
        seedIfAbsent(KEY_NCEP_PATH, properties.getNcepPath() != null ? properties.getNcepPath() : MeteorologyConfig.getNcepPath(),
                "NCEP 数据目录");
        seedIfAbsent(KEY_ECMWF_PATH, properties.getEcmwfPath() != null ? properties.getEcmwfPath() : MeteorologyConfig.getEcmwfPath(),
                "ECMWF 数据目录");
        seedIfAbsent(KEY_UPLOAD_PATH, properties.getUploadPath() != null ? properties.getUploadPath() : MeteorologyConfig.getUploadPath(),
                "报告与上传目录");
        seedIfAbsent(KEY_THREDDS_HOST, properties.getThreddsHost() != null ? properties.getThreddsHost() : MeteorologyConfig.getThreddsHost(),
                "THREDDS 服务地址");
        seedIfAbsent(KEY_AUTO_CREATE_DIR, String.valueOf(properties.isAutoCreateDirectory()),
                "目录不存在时自动创建");
        apply(readAll());
        log.info("系统配置加载完成: {}", readAll());
    }

    private void seedIfAbsent(String key, String value, String description) {
        if (repository.existsById(key)) {
            return;
        }
        SystemConfigEntity entity = new SystemConfigEntity();
        entity.setConfigKey(key);
        entity.setConfigValue(value);
        entity.setDescription(description);
        entity.setUpdateTime(LocalDateTime.now());
        repository.save(entity);
    }

    public Map<String, String> readAll() {
        Map<String, String> result = new LinkedHashMap<>();
        for (SystemConfigEntity entity : repository.findAll()) {
            result.put(entity.getConfigKey(), entity.getConfigValue());
        }
        return result;
    }

    /**
     * 前端展示用配置。
     */
    public Map<String, Object> view() {
        Map<String, String> stored = readAll();
        Map<String, Object> view = new LinkedHashMap<>();
        view.put("profile", MeteorologyConfig.getProfile());
        view.put("ncepPath", MeteorologyConfig.getNcepPath());
        view.put("ecmwfPath", MeteorologyConfig.getEcmwfPath());
        view.put("uploadPath", MeteorologyConfig.getUploadPath());
        view.put("threddsHost", MeteorologyConfig.getThreddsHost());
        view.put("autoCreateDirectory", MeteorologyConfig.isAutoCreateDirectory());
        view.put("stored", stored);
        return view;
    }

    @Transactional
    public Map<String, Object> update(Map<String, String> values) {
        if (values == null || values.isEmpty()) {
            return view();
        }
        values.forEach((key, value) -> {
            SystemConfigEntity entity = repository.findById(key).orElseGet(() -> {
                SystemConfigEntity created = new SystemConfigEntity();
                created.setConfigKey(key);
                return created;
            });
            entity.setConfigValue(value);
            entity.setUpdateTime(LocalDateTime.now());
            repository.save(entity);
        });
        apply(readAll());
        return view();
    }

    private void apply(Map<String, String> values) {
        String profile = values.get(KEY_PROFILE);
        if (profile != null && !profile.isEmpty()) {
            MeteorologyConfig.setProfile(profile);
        }
        String ncepPath = values.get(KEY_NCEP_PATH);
        if (ncepPath != null && !ncepPath.isEmpty()) {
            MeteorologyConfig.setNcepPath(ncepPath);
        }
        String ecmwfPath = values.get(KEY_ECMWF_PATH);
        if (ecmwfPath != null && !ecmwfPath.isEmpty()) {
            MeteorologyConfig.setEcmwfPath(ecmwfPath);
        }
        String uploadPath = values.get(KEY_UPLOAD_PATH);
        if (uploadPath != null && !uploadPath.isEmpty()) {
            MeteorologyConfig.setUploadPath(uploadPath);
        }
        String threddsHost = values.get(KEY_THREDDS_HOST);
        if (threddsHost != null) {
            MeteorologyConfig.setThreddsHost(threddsHost);
        }
        String autoCreate = values.get(KEY_AUTO_CREATE_DIR);
        if (autoCreate != null) {
            MeteorologyConfig.setAutoCreateDirectory(Boolean.parseBoolean(autoCreate));
        }
    }

}
