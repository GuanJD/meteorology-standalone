package cn.iocoder.meteorology.download.enums;

import lombok.Getter;

import java.util.Arrays;
import java.util.List;

/**
 * 气象模型类型。
 */
@Getter
public enum StrategyModelType {

    NCEP("NCEP", "美国国家环境预报中心", "NCEP美国国家环境预报中心"),

    NCEP_GFS("NCEP_GFS", "", "GFS"),

    NCEP_WAVE("NCEP_WAVE", "", "GFS-wave"),

    ECMWF("ECMWF", "", "ECMWF欧洲中期天气预报中心"),

    ECMWF_AIFS("ECMWF_AIFS", "", "AIFS");

    private final String code;

    private final String zhName;

    private final String showName;

    StrategyModelType(String code, String zhName, String showName) {
        this.code = code;
        this.zhName = zhName;
        this.showName = showName;
    }

    public static final List<String> canFilterList = Arrays.asList(NCEP_GFS.code, NCEP_WAVE.code);

    public static StrategyModelType getByCode(String code) {
        for (StrategyModelType modelType : values()) {
            if (modelType.getCode().equals(code)) {
                return modelType;
            }
        }
        return null;
    }

}
