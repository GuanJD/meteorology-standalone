package cn.iocoder.meteorology.analysis.enums;

import lombok.Getter;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * NCEP 气象变量枚举。
 */
@Getter
public enum NCEPVarEnum {

    NCEP_ATMOS_CLOUD("TCDC", "Total_cloud_cover_isobaric", "", "总云量", "%"),

    NCEP_ATMOS_TEMPERATURE("TMP", "Temperature_surface", "", "温度", "K"),

    NCEP_ATMOS_TEMPERATURE_ISO("TMP_ISO", "Temperature_isobaric", "", "等压温度", "K"),

    NCEP_ATMOS_WIND_SPEED("GUST", "Wind_speed_gust_surface", "", "风速", "m/s"),

    NCEP_ATMOS_RELATIVE_HUMIDITY_ISO("RH_ISO", "Relative_humidity_isobaric", "", "等压相对湿度", "%"),

    NCEP_ATMOS_RELATIVE_HUMIDITY("RH", "Relative_humidity_height_above_ground", "", "相对湿度", "%"),

    NCEP_ATMOS_U_WIND("UGRD", "u-component_of_wind_isobaric", "", "风的U分量", "m/s"),

    NCEP_ATMOS_V_WIND("VGRD", "v-component_of_wind_isobaric", "", "风的V分量", "m/s"),

    NCEP_ATMOS_PRECIPITATION("CRAIN", "Categorical_Rain_surface", "", "降雨量", "mm"),

    NCEP_ATMOS_CATEGORICAL_SNOW("CSNOW", "Categorical_Snow_surface", "", "降雪量", "mm"),

    NCEP_ATMOS_VISIBILITY("VIS", "Visibility_surface", "", "能见度", "m"),

    NCEP_ATMOS_DEWPOINT_TEMPERATURE("DPT", "Dewpoint_temperature_height_above_ground", "", "露点温度", "K"),

    NCEP_ATMOS_CAPE("CAPE", "Convective_available_potential_energy_surface", "", "对流有效位能", "J/kg"),

    NCEP_ATMOS_APCP("APCP", "Total_precipitation_surface_Mixed_intervals_Accumulation", "", "总降水量", "kg/m^2"),

    NCEP_ATMOS_CFRZR("CFRZR", "Categorical_Freezing_Rain_surface", "", "冻雨量", ""),

    NCEP_WAVE_DIRECTION_OF_WIND("WVDIR", "Direction_of_wind_waves_surface", "", "风向", "deg"),

    NCEP_WAVE_DIRECTION_OF_SWEEL("SWDIR", "Direction_of_swell_waves_ordered_sequence_of_data", "", "涌浪的方向", "deg"),

    NCEP_WAVE_PRIMARY_WAVE_DIRECTION("DIRPW", "Primary_wave_direction_surface", "", "主导波方向", "deg"),

    NCEP_WAVE_PRIMARY_WAVE_MEAN_PERIOD("PERPW", "Primary_wave_mean_period_surface", "", "主导波平均周期", "s"),

    NCEP_WAVE_WIND_SWELL_COMBINED_HEIGHT("HTSGW", "Significant_height_of_combined_wind_waves_and_swell_surface", "", "综合风浪和涌浪的显著波高", "m"),

    NCEP_WAVE_WIND_SPEED("W-WindSpeed", "Wind_speed_surface", "", "风速", "m/s"),

    NCEP_WAVE_WIND_HEIGHT("WVHGT", "Significant_height_of_wind_waves_surface", "", "风浪的显著波高", "m"),

    NCEP_WAVE_WAVE_HEIGHT("SWELL", "Significant_height_of_swell_waves_ordered_sequence_of_data", "", "涌浪的显著波高", "m"),

    NCEP_WAVE_WIND_PERIOD("WVPER", "Mean_period_of_wind_waves_surface", "", "风浪的平均周期", "m"),

    NCEP_WAVE_WAVE_PERIOD("SWPER", "Mean_period_of_swell_waves_ordered_sequence_of_data", "", "涌浪的平均周期", "s"),

    NCEP_WAVE_U_WIND("W-UGRD", "u-component_of_wind_surface", "", "风的U分量", "m/s"),

    NCEP_WAVE_V_WIND("W-VGRD", "v-component_of_wind_surface", "", "风的V分量", "m/s");

    private final String name;

    private final String code;

    private final String enDescription;

    private final String cnDescription;

    private final String unit;

    NCEPVarEnum(String name, String code, String enDescription, String cnDescription, String unit) {
        this.name = name;
        this.code = code;
        this.enDescription = enDescription;
        this.cnDescription = cnDescription;
        this.unit = unit;
    }

    public static final Map<String, NCEPVarEnum> NAME_MAP = Arrays.stream(values())
            .collect(Collectors.toMap(NCEPVarEnum::getName, e -> e));

    public static final Map<String, NCEPVarEnum> CODE_MAP = Arrays.stream(values())
            .collect(Collectors.toMap(NCEPVarEnum::getCode, e -> e));

    /**
     * 根据枚举名称获取 code，未找到时返回温度 code。
     */
    public static String getCodeByName(String name) {
        for (NCEPVarEnum value : values()) {
            if (value.name.equalsIgnoreCase(name)) {
                return value.code;
            }
        }
        return NCEP_ATMOS_TEMPERATURE.code;
    }

}
