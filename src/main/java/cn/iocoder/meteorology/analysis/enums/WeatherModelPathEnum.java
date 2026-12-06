package cn.iocoder.meteorology.analysis.enums;

import cn.iocoder.meteorology.common.config.MeteorologyConfig;
import lombok.Getter;

/**
 * 气象模型数据路径。
 */
@Getter
public enum WeatherModelPathEnum {

    GFS("GFS", MeteorologyConfig.getNcepPath()),

    GFS_WAVE("GFS-WAVE", MeteorologyConfig.getNcepPath()),

    ECMWF("ECMWF", MeteorologyConfig.getEcmwfPath());

    private final String code;

    private final String path;

    WeatherModelPathEnum(String code, String path) {
        this.code = code;
        this.path = path;
    }

}
