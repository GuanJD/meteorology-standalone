package cn.iocoder.meteorology.download.util;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.SecureUtil;
import cn.iocoder.meteorology.common.config.MeteorologyConfig;
import cn.iocoder.meteorology.download.constant.DownloadConstants;
import cn.iocoder.meteorology.download.enums.DownloadMethod;
import cn.iocoder.meteorology.download.enums.StrategyModelType;
import cn.iocoder.meteorology.download.model.DownloadConfig;
import cn.iocoder.meteorology.download.model.DownloadSimpleParam;
import cn.iocoder.meteorology.download.model.DownloadStrategy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import static cn.iocoder.meteorology.download.constant.DownloadConstants.*;
import static cn.iocoder.meteorology.download.enums.DownloadMethod.grib;
import static cn.iocoder.meteorology.download.enums.DownloadMethod.https;
import static cn.iocoder.meteorology.download.enums.StrategyModelType.ECMWF_AIFS;
import static cn.iocoder.meteorology.download.enums.StrategyModelType.NCEP_GFS;
import static cn.iocoder.meteorology.download.enums.StrategyModelType.NCEP_WAVE;

/**
 * 下载地址构建器（从 DownloadStrategyServiceImpl 中的纯 URL 构建逻辑抽取）。
 */
public final class DownloadUrlBuilder {

    private static final Logger log = LoggerFactory.getLogger(DownloadUrlBuilder.class);

    private DownloadUrlBuilder() {
    }

    /**
     * 根据策略补齐下载配置。
     */
    public static DownloadConfig buildDownloadConfig(DownloadStrategy strategy) {
        DownloadConfig config = strategy.getDownloadConfig() != null
                ? strategy.getDownloadConfig() : new DownloadConfig();
        config.setDataType(strategy.getDataType());
        if (ECMWF_AIFS.getCode().equals(strategy.getModelType())) {
            config.setBaseHost(ECMWF_DOWNLOAD_HOST + SPLIT + FORECASTS);
            config.setModelType(ECMWF_AIFS.getCode());
            config.setDownloadMethod(https.name());
            config.setSubdir(AIFS_SINGLE);
            config.setPgrb(_0P25 + OPER);
            config.setFile(ECMWF_ATMOS_HTTPS_FILE_TEMPLATE);
            config.setDataType(strategy.getDataType());
            return config;
        }
        if (NCEP_GFS.getCode().equals(strategy.getModelType())) {
            if (https.name().equals(strategy.getDownloadMethod())) {
                config.setBaseHost(NCEP_HTTP_BASE_HOST);
                config.setModelType(NCEP_GFS.getCode());
                config.setDownloadMethod(https.name());
                config.setDate(NCEP_HTTPS_DATE_TEMPLATE);
                config.setSubdir(ATMOS);
                config.setFile(NCEP_ATMOS_HTTPS_FILE_TEMPLATE);
                return config;
            }
            if (grib.name().equals(strategy.getDownloadMethod())) {
                config.setBaseHost(NCEP_DOWNLOAD_NORMAL_HOST);
                config.setModelType(NCEP_GFS.getCode());
                config.setDownloadMethod(grib.name());
                config.setDate(NCEP_HTTPS_DATE_TEMPLATE);
                config.setSubdir(ATMOS);
                config.setFile(NCEP_ATMOS_HTTPS_FILE_TEMPLATE);
                return config;
            }
        }
        if (NCEP_WAVE.getCode().equals(strategy.getModelType())) {
            if (https.name().equals(strategy.getDownloadMethod())) {
                config.setBaseHost(NCEP_HTTP_BASE_HOST);
                config.setModelType(NCEP_WAVE.getCode());
                config.setDownloadMethod(https.name());
                config.setDate(NCEP_HTTPS_DATE_TEMPLATE);
                config.setSubdir(ATMOS);
                config.setPgrb(GRIDDED);
                config.setFile(NCEP_WAVE_HTTPS_FILE_TEMPLATE);
                return config;
            }
            if (grib.name().equals(strategy.getDownloadMethod())) {
                config.setBaseHost(NCEP_WAVE_GRIB_BASE_HOST);
                config.setModelType(NCEP_WAVE.getCode());
                config.setDownloadMethod(grib.name());
                config.setDate(NCEP_HTTPS_DATE_TEMPLATE);
                config.setSubdir(WAVE);
                config.setPgrb(GRIDDED);
                config.setFile(NCEP_ATMOS_HTTPS_FILE_TEMPLATE);
            }
        }
        return config;
    }

    /**
     * 测试连接。
     */
    public static boolean testConnect(DownloadStrategy query) {
        String modelType = query.getModelType();
        String downloadMethod = query.getDownloadMethod();
        DateTime today = DateUtil.date(LocalDate.now().minusDays(1).atTime(LocalTime.MIN));
        String date = DateUtil.format(today, DatePattern.PURE_DATE_PATTERN);

        if (ECMWF_AIFS.getCode().equals(modelType)) {
            String datetime = DateUtil.format(today, DatePattern.PURE_DATETIME_FORMAT);
            String connectUrl = String.format(ECMWF_CONNECT_TEMPLATE, date, CYCLE_18 + Z, _0P25, datetime, _0);
            log.info(connectUrl);
            return CustomDownloader.preCheckDownloadUrl(connectUrl);
        }
        if (NCEP_GFS.getCode().equals(modelType)) {
            if (DownloadMethod.grib.name().equals(downloadMethod)) {
                String connectUrl;
                if (Objects.nonNull(query.getDownloadConfig())) {
                    String filterUrl = "";
                    if (StrUtil.isNotBlank(query.getDownloadConfig().getFilterUrl())) {
                        filterUrl = query.getDownloadConfig().getFilterUrl();
                    }
                    connectUrl = String.format(NCEP_ATMOS_GRIB_CONNECT_NO_FILTER_TEMPLATE,
                            date, CYCLE_18, CYCLE_18, COUNT_ZERO) + filterUrl;
                } else {
                    connectUrl = String.format(NCEP_GRIB_CONNECT_TEMPLATE, date);
                }
                log.info(connectUrl);
                return CustomDownloader.preCheckDownloadUrl(connectUrl);
            }
            if (https.name().equals(downloadMethod)) {
                String connectUrl = String.format(NCEP_ATMOS_HTTP_CONNECT_TEMPLATE, date);
                log.info(connectUrl);
                return CustomDownloader.preCheckDownloadUrl(connectUrl);
            }
            if (DownloadMethod.OpenDAP.name().equals(downloadMethod)) {
                String connectUrl = String.format(NCEP_ATMOS_OPENDAP_CONNECT_TEMPLATE, date);
                log.info(connectUrl);
                return CustomDownloader.preCheckDownloadUrl(connectUrl);
            }
        }
        if (DownloadMethod.grib.name().equals(downloadMethod)) {
            String connectUrl;
            if (Objects.nonNull(query.getDownloadConfig())) {
                String filterUrl = "";
                if (StrUtil.isNotBlank(query.getDownloadConfig().getFilterUrl())) {
                    filterUrl = query.getDownloadConfig().getFilterUrl();
                }
                connectUrl = String.format(NCEP_WAVE_GRIB_CONNECT_NO_FILTER_TEMPLATE,
                        date, CYCLE_18, CYCLE_18, COUNT_ZERO) + filterUrl;
            } else {
                connectUrl = String.format(NCEP_WAVE_GRIB_CONNECT_TEMPLATE, date);
            }
            log.info(connectUrl);
            return CustomDownloader.preCheckDownloadUrl(connectUrl);
        }
        if (https.name().equals(downloadMethod)) {
            String connectUrl = String.format(NCEP_WAVE_HTTP_CONNECT_TEMPLATE, date);
            log.info(connectUrl);
            return CustomDownloader.preCheckDownloadUrl(connectUrl);
        }
        if (DownloadMethod.OpenDAP.name().equals(downloadMethod)) {
            String connectUrl = String.format(NCEP_WAVE_OPENDAP_CONNECT_TEMPLATE, date);
            log.info(connectUrl);
            return CustomDownloader.preCheckDownloadUrl(connectUrl);
        }
        return false;
    }

    /**
     * 构建完整下载 URL 列表及保存目录。
     */
    public static DownloadSimpleParam buildFullDownloadURL(DownloadConfig downloadConfig) {
        log.info("开始构建气象文件下载 URL, 参数: {}", downloadConfig);
        DateTime today = DateUtil.date(LocalDate.now().minusDays(1).atTime(LocalTime.MIN));
        String date = DateUtil.format(today, DatePattern.PURE_DATE_PATTERN);
        DownloadSimpleParam result = new DownloadSimpleParam();
        result.setFileDate(today);
        List<DownloadSimpleParam.SimpleFile> simpleFiles = new ArrayList<>();

        if (ECMWF_AIFS.getCode().equals(downloadConfig.getModelType())) {
            log.info("触发构建 ECMWF_AIFS -- https 方式下载");
            StringBuilder one = new StringBuilder();
            one.append(ECMWF_DOWNLOAD_HOST).append(SPLIT);
            StringBuilder dir = new StringBuilder();
            dir.append(FORECASTS).append(SPLIT).append(date).append(SPLIT)
                    .append(CYCLE_18).append(Z).append(SPLIT).append(AIFS_SINGLE).append(SPLIT)
                    .append(_0P25).append(SPLIT).append(OPER).append(SPLIT);
            one.append(dir);
            String dateTime = date + CYCLE_18 + MMSS_ZERO;
            int totalHours = 7 * 24;
            for (int h = 0; h <= totalHours; h += 6) {
                DownloadSimpleParam.SimpleFile simpleFile = new DownloadSimpleParam.SimpleFile();
                String fileName = String.format(ECMWF_ATMOS_HTTPS_FILE_TEMPLATE, dateTime, h);
                String filePath = one + fileName;
                log.info("本次构建: {}", filePath);
                simpleFile.setFileName(fileName);
                simpleFile.setFilePath(filePath);
                simpleFiles.add(simpleFile);
            }
            result.setSaveDir(buildSaveDir(MeteorologyConfig.getEcmwfPath(), downloadConfig, dir.toString()));
            result.setSimpleFiles(simpleFiles);
            result.setModelType(ECMWF_AIFS.getCode());
            return result;
        }

        if (NCEP_WAVE.getCode().equals(downloadConfig.getModelType())) {
            if (https.name().equals(downloadConfig.getDownloadMethod())) {
                log.info("触发构建 NCEP_WAVE -- https 方式下载");
                StringBuilder one = new StringBuilder();
                one.append(NCEP_HTTP_BASE_HOST);
                StringBuilder dir = new StringBuilder();
                dir.append(String.format(NCEP_HTTPS_DATE_TEMPLATE, date)).append(SPLIT)
                        .append(CYCLE_18).append(SPLIT).append(WAVE).append(SPLIT).append(GRIDDED).append(SPLIT);
                one.append(dir);
                int totalHours = 7 * 24;
                for (int h = 0; h <= totalHours; h++) {
                    if (h > 120) {
                        h += 2;
                    }
                    DownloadSimpleParam.SimpleFile simpleFile = new DownloadSimpleParam.SimpleFile();
                    String hStr = String.format("%03d", h);
                    String fileName = String.format(NCEP_WAVE_GRIB_FILE_TEMPLATE, CYCLE_18, hStr);
                    String filePath = one + fileName;
                    log.info("NCEP_WAVE--https-本次构建: {}", filePath);
                    simpleFile.setFileName(fileName);
                    simpleFile.setFilePath(filePath);
                    simpleFiles.add(simpleFile);
                }
                result.setSaveDir(buildSaveDir(MeteorologyConfig.getNcepPath(), downloadConfig, dir.toString()));
                result.setSimpleFiles(simpleFiles);
                result.setModelType(NCEP_WAVE.getCode());
                return result;
            }
            if (grib.name().equals(downloadConfig.getDownloadMethod())) {
                log.info("触发构建 NCEP_WAVE -- grib 方式下载");
                StringBuilder one = new StringBuilder();
                one.append(NCEP_WAVE_GRIB_BASE_HOST).append(CONCAT_DIR).append(SPLIT);
                StringBuilder dir = new StringBuilder();
                dir.append(String.format(NCEP_HTTPS_DATE_TEMPLATE, date)).append(SPLIT)
                        .append(CYCLE_18).append(SPLIT).append(WAVE).append(SPLIT).append(GRIDDED);
                one.append(dir).append(CONCAT_FILE);
                String filterURL = StrUtil.isNotBlank(downloadConfig.getFilterUrl())
                        ? downloadConfig.getFilterUrl() : "";
                int totalHours = 7 * 24;
                for (int h = 0; h <= totalHours; h++) {
                    if (h > 120) {
                        h += 2;
                    }
                    DownloadSimpleParam.SimpleFile simpleFile = new DownloadSimpleParam.SimpleFile();
                    String hStr = String.format("%03d", h);
                    String fileName = String.format(NCEP_WAVE_GRIB_FILE_TEMPLATE, CYCLE_18, hStr);
                    String filePath = one + fileName + filterURL;
                    log.info("NCEP_WAVE--grib-本次构建: {}", filePath);
                    simpleFile.setFileName(fileName);
                    simpleFile.setFilePath(filePath);
                    simpleFiles.add(simpleFile);
                }
                result.setSaveDir(buildSaveDir(MeteorologyConfig.getNcepPath(), downloadConfig, dir.toString()));
                result.setSimpleFiles(simpleFiles);
                result.setModelType(NCEP_WAVE.getCode());
                return result;
            }
        }

        if (NCEP_GFS.getCode().equals(downloadConfig.getModelType())) {
            if (https.name().equals(downloadConfig.getDownloadMethod())) {
                log.info("触发构建 NCEP_GFS -- https 方式下载");
                StringBuilder one = new StringBuilder();
                one.append(NCEP_HTTP_BASE_HOST);
                StringBuilder dir = new StringBuilder();
                dir.append(String.format(NCEP_HTTPS_DATE_TEMPLATE, date)).append(SPLIT)
                        .append(CYCLE_18).append(SPLIT).append(ATMOS).append(SPLIT);
                one.append(dir);
                int totalHours = 7 * 24;
                for (int h = 0; h <= totalHours; h++) {
                    if (h > 120) {
                        h += 2;
                    }
                    DownloadSimpleParam.SimpleFile simpleFile = new DownloadSimpleParam.SimpleFile();
                    String hStr = String.format("%03d", h);
                    String fileName = String.format(NCEP_ATMOS_HTTPS_FILE_TEMPLATE, CYCLE_18, hStr);
                    String filePath = one + fileName;
                    log.info("NCEP_GFS--https-本次构建: {}", filePath);
                    simpleFile.setFileName(fileName);
                    simpleFile.setFilePath(filePath);
                    simpleFiles.add(simpleFile);
                }
                result.setSaveDir(buildSaveDir(MeteorologyConfig.getNcepPath(), downloadConfig, dir.toString()));
                result.setSimpleFiles(simpleFiles);
                result.setModelType(NCEP_GFS.getCode());
                return result;
            }
            if (grib.name().equals(downloadConfig.getDownloadMethod())) {
                log.info("触发构建 NCEP_GFS -- grib 方式下载");
                StringBuilder one = new StringBuilder();
                one.append(NCEP_DOWNLOAD_NORMAL_HOST).append(CONCAT_DIR).append(SPLIT);
                StringBuilder dir = new StringBuilder();
                dir.append(String.format(NCEP_HTTPS_DATE_TEMPLATE, date)).append(SPLIT)
                        .append(CYCLE_18).append(SPLIT).append(ATMOS);
                one.append(dir).append(CONCAT_FILE);
                String filterURL = StrUtil.isNotBlank(downloadConfig.getFilterUrl())
                        ? downloadConfig.getFilterUrl() : "";
                int totalHours = 7 * 24;
                for (int h = 0; h <= totalHours; h++) {
                    if (h > 120) {
                        h += 2;
                    }
                    DownloadSimpleParam.SimpleFile simpleFile = new DownloadSimpleParam.SimpleFile();
                    String hStr = String.format("%03d", h);
                    String fileName = String.format(NCEP_ATMOS_HTTPS_FILE_TEMPLATE, CYCLE_18, hStr);
                    String filePath = one + fileName + filterURL;
                    log.info("NCEP_GFS--grib-本次构建: {}", filePath);
                    simpleFile.setFileName(fileName);
                    simpleFile.setFilePath(filePath);
                    simpleFiles.add(simpleFile);
                }
                result.setSaveDir(buildSaveDir(MeteorologyConfig.getNcepPath(), downloadConfig, dir.toString()));
                result.setSimpleFiles(simpleFiles);
                result.setModelType(NCEP_GFS.getCode());
                return result;
            }
        }
        return null;
    }

    /**
     * 构建保存目录。自定义数据会额外加上 custom/{code}/ 前缀。
     */
    public static String buildSaveDir(String basePath, DownloadConfig downloadConfig, String relativeDir) {
        if (CUSTOM.equals(downloadConfig.getDataType()) && StrUtil.isNotBlank(downloadConfig.getCode())) {
            return basePath + CUSTOM + SPLIT + downloadConfig.getCode() + SPLIT + relativeDir;
        }
        return basePath + relativeDir;
    }

    /**
     * 生成策略唯一 code：md5(dataType + id)。
     */
    public static String buildDownloadCode(String dataType, Long id) {
        return SecureUtil.md5(dataType + id);
    }

    public static String buildParamString(List<String> vars) {
        return vars.stream()
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(var -> "&var_" + var + "=on")
                .collect(Collectors.joining());
    }

    public static String buildLevString(List<String> levs) {
        return levs.stream()
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(lev -> "&lev_" + lev.replace(" ", "_") + "=on")
                .collect(Collectors.joining());
    }

}
