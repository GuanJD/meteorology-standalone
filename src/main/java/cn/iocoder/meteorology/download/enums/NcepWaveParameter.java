package cn.iocoder.meteorology.download.enums;

import java.util.Arrays;
import java.util.Optional;

/**
 * NCEP 海浪参数枚举（严格按文档顺序）。
 */
public enum NcepWaveParameter {

    WIND("WIND", "Wind Speed [m/s]", "风速，单位是米每秒（m/s）"),

    WDIR("WDIR", "Wind Direction (from which blowing) [degtrue]", "风向，表示风从哪个方向吹来，单位是真方向角度（degtrue）"),

    UGRD("UGRD", "U-Component of Wind [m/s]", "风的U分量，即东西方向的风速，单位是米每秒（m/s）"),

    VGRD("VGRD", "V-Component of Wind [m/s]", "风的V分量，即南北方向的风速，单位是米每秒（m/s）"),

    HTSGW("HTSGW", "Significant Height of Combined Wind Waves and Swell [m]", "综合风浪和涌浪的显著波高，单位是米（m）"),

    PERPW("PERPW", "Primary Wave Mean Period [s]", "主导波平均周期，单位是秒（s）"),

    DIRPW("DIRPW", "Primary Wave Direction [deg]", "主导波方向，单位是度（deg）"),

    WVHGT("WVHGT", "Significant Height of Wind Waves [m]", "风浪的显著波高，单位是米（m）"),

    SWELL("SWELL", "Significant Height of Swell Waves [m]", "涌浪的显著波高，单位是米（m）"),

    WVPER("WVPER", "Mean Period of Wind Waves [s]", "风浪的平均周期，单位是秒（s）"),

    SWPER("SWPER", "Mean Period of Swell Waves [s]", "涌浪的平均周期，单位是秒（s）"),

    WVDIR("WVDIR", "Direction of Wind Waves [deg]", "风浪的方向，单位是度（deg）"),

    SWDIR("SWDIR", "Direction of Swell Waves [deg]", "涌浪的方向，单位是度（deg）");

    private final String code;

    private final String enDescription;

    private final String cnDescription;

    NcepWaveParameter(String code, String enDescription, String cnDescription) {
        this.code = code;
        this.enDescription = enDescription;
        this.cnDescription = cnDescription;
    }

    public String getCode() {
        return code;
    }

    public String getEnDescription() {
        return enDescription;
    }

    public String getCnDescription() {
        return cnDescription;
    }

    public static Optional<NcepWaveParameter> fromCode(String code) {
        return Arrays.stream(values())
                .filter(param -> param.code.equals(code))
                .findFirst();
    }

}
