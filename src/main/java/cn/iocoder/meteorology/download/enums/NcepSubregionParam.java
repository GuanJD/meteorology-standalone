package cn.iocoder.meteorology.download.enums;

import lombok.Getter;

import java.util.Arrays;
import java.util.List;

/**
 * NCEP 子区域参数。
 */
@Getter
public enum NcepSubregionParam {

    SUBREGION("subregion", "是否启用子区域", "Enable subregion"),

    LEFTLON("leftlon", "左经度", "Left longitude (West)"),

    RIGHTLON("rightlon", "右经度", "Right longitude (East)"),

    TOPLAT("toplat", "最高纬度", "Top latitude (North)"),

    BOTTOMLAT("bottomlat", "底部纬度", "Bottom latitude (South)");

    private final String param;

    private final String zhName;

    private final String enName;

    NcepSubregionParam(String param, String zhName, String enName) {
        this.param = param;
        this.zhName = zhName;
        this.enName = enName;
    }

    public static final List<String> regionZhList = Arrays.asList(
            LEFTLON.zhName, RIGHTLON.zhName, TOPLAT.zhName, BOTTOMLAT.zhName);

    public static NcepSubregionParam getByZhName(String zhName) {
        for (NcepSubregionParam param : values()) {
            if (zhName.equals(param.zhName)) {
                return param;
            }
        }
        return null;
    }

}
