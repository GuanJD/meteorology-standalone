package cn.iocoder.meteorology.analysis.constant;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;

import java.util.List;
import java.util.Set;

/**
 * 分析模块常量（从原 AnalysisConstants 抽取）。
 */
public final class AnalysisConstants {

    private AnalysisConstants() {
    }

    public static final String NCEP_ATMOS_FILE_NAME_TEMPLATE = "gfs.t%sz.pgrb2.0p25.f%s";

    public static final String NCEP_WAVE_FILE_NAME_TEMPLATE = "gfswave.t%sz.global.0p25.f%s.grib2";

    public static final String ECMWF_FILE_NAME_TEMPLATE = "%s180000-%sh-oper-fc.grib2";

    public static final String _18 = "18";

    public static final String _18z = "18z";

    public static final double GRID_SIZE = 0.25;

    public static final String _0p25 = "0p25";

    public static final String NCEP_STR = "ncep";

    public static final String ECMWF_STR = "ecmwf";

    public static final String ATMOS = "atmos";

    public static final String WAVE = "wave";

    public static final String FORECASTS = "forecasts";

    public static final String AIFS_SINGLE = "aifs-single";

    public static final String GRIDDED = "gridded";

    public static final String OPER = "oper";

    public static final String SPLIT = "/";

    public static final String GFS_CATALOG_TEMPLATE = "gfs.%s";

    public static final String REGION_CHINA_PARAM = "&north=54.000&west=73.000&east=136.000&south=4.000";

    public static final String REGION_JIANGSU_PARAM = "&north=35.080&west=116.210&east=121.560&south=30.450";

    public static final String REGION_PARAM_TEMPLATE = "&north=%s&west=%s&east=%s&south=%s";

    public static final String STARTLON = "115.000";

    public static final String ENDLON = "125.000";

    public static final String STARTLAT = "30.000";

    public static final String ENDLAT = "40.000";

    public static final String LATITUDE = "latitude";

    public static final String LONGITUDE = "longitude";

    public static final String LAT = "lat";

    public static final String LON = "lon";

    public static final String NCEP_ATMOS_CLOUD = "Total_cloud_cover_isobaric";

    public static final String NCEP_ATMOS_TEMPERATURE = "Temperature_surface";

    public static final String NCEP_ATMOS_TEMPERATURE_ISO = "Temperature_isobaric";

    public static final String NCEP_ATMOS_DEWPOINT_TEMPERATURE = "Dewpoint_temperature_height_above_ground";

    public static final String NCEP_ATMOS_CAPE = "Convective_available_potential_energy_surface";

    public static final String NCEP_ATMOS_WIND_SPEED = "Wind_speed_gust_surface";

    public static final String NCEP_ATMOS_RELATIVE_HUMIDITY = "Relative_humidity_isobaric";

    public static final String NCEP_ATMOS_RELATIVE_HUMIDITY_ABOVE_GROUND = "Relative_humidity_height_above_ground";

    public static final String NCEP_ATMOS_CATEGORICAL_RAIN = "Categorical_Rain_surface";

    public static final String NCEP_ATMOS_TOTAL_RAIN = "Total_precipitation_surface_Mixed_intervals_Accumulation";

    public static final String NCEP_ATMOS_CATEGORICAL_SNOW = "Categorical_Snow_surface";

    public static final String NCEP_ATMOS_VISIBILITY = "Visibility_surface";

    public static final String NCEP_ATMOS_U_WIND = "u-component_of_wind_isobaric";

    public static final String NCEP_ATMOS_V_WIND = "v-component_of_wind_isobaric";

    public static final String NCEP_ATMOS_CFRZR = "Categorical_Freezing_Rain_surface";

    public static final Set<String> NCEP_ATMOS_PARAM_LIST = Sets.newHashSet(
            NCEP_ATMOS_CLOUD, NCEP_ATMOS_TEMPERATURE, NCEP_ATMOS_WIND_SPEED, NCEP_ATMOS_CATEGORICAL_RAIN,
            NCEP_ATMOS_DEWPOINT_TEMPERATURE, NCEP_ATMOS_CAPE, NCEP_ATMOS_TEMPERATURE_ISO,
            NCEP_ATMOS_RELATIVE_HUMIDITY_ABOVE_GROUND, NCEP_ATMOS_CFRZR, NCEP_ATMOS_RELATIVE_HUMIDITY,
            NCEP_ATMOS_U_WIND, NCEP_ATMOS_V_WIND, NCEP_ATMOS_TOTAL_RAIN, NCEP_ATMOS_CATEGORICAL_SNOW,
            NCEP_ATMOS_VISIBILITY);

    public static final List<String> THREDDS_PARAM_LIST = Lists.newArrayList(
            NCEP_ATMOS_TEMPERATURE, NCEP_ATMOS_WIND_SPEED, NCEP_ATMOS_RELATIVE_HUMIDITY,
            NCEP_ATMOS_RELATIVE_HUMIDITY, NCEP_ATMOS_TOTAL_RAIN);

    public static final String NCEP_WAVE_DIRECTION_OF_WIND = "Direction_of_wind_waves_surface";

    public static final String NCEP_WAVE_DIRECTION_OF_SWEEL = "Direction_of_swell_waves_ordered_sequence_of_data";

    public static final String NCEP_WAVE_PRIMARY_WAVE_DIRECTION = "Primary_wave_direction_surface";

    public static final String NCEP_WAVE_PRIMARY_WAVE_MEAN_PERIOD = "Primary_wave_mean_period_surface";

    public static final String NCEP_WAVE_WIND_SWELL_COMBINED_HEIGHT = "Significant_height_of_combined_wind_waves_and_swell_surface";

    public static final String NCEP_WAVE_WIND_SPEED = "Wind_speed_surface";

    public static final String NCEP_WAVE_WIND_HEIGHT = "Significant_height_of_wind_waves_surface";

    public static final String NCEP_WAVE_WAVE_HEIGHT = "Significant_height_of_swell_waves_ordered_sequence_of_data";

    public static final String NCEP_WAVE_WIND_PERIOD = "Mean_period_of_wind_waves_surface";

    public static final String NCEP_WAVE_WAVE_PERIOD = "Mean_period_of_swell_waves_ordered_sequence_of_data";

    public static final String NCEP_WAVE_U_WIND = "u-component_of_wind_surface";

    public static final String NCEP_WAVE_V_WIND = "v-component_of_wind_surface";

    public static final List<String> NCEP_WAVE_PARAM_LIST = Lists.newArrayList(
            NCEP_WAVE_DIRECTION_OF_WIND, NCEP_WAVE_DIRECTION_OF_SWEEL, NCEP_WAVE_PRIMARY_WAVE_DIRECTION,
            NCEP_WAVE_PRIMARY_WAVE_MEAN_PERIOD, NCEP_WAVE_WAVE_HEIGHT, NCEP_WAVE_WIND_PERIOD,
            NCEP_WAVE_WAVE_PERIOD, NCEP_WAVE_U_WIND, NCEP_WAVE_V_WIND, NCEP_WAVE_WIND_SWELL_COMBINED_HEIGHT,
            NCEP_WAVE_WIND_SPEED, NCEP_WAVE_WIND_HEIGHT);

    public static final Set<String> WEATHER_FORECAST_NCEP_WAVE_PARAMS = Sets.newHashSet(
            NCEP_WAVE_WIND_HEIGHT, NCEP_WAVE_WAVE_HEIGHT, NCEP_WAVE_U_WIND, NCEP_WAVE_V_WIND,
            NCEP_WAVE_WIND_SPEED, NCEP_WAVE_PRIMARY_WAVE_MEAN_PERIOD);

    public static final String REMAIN_PARAM = "&horizStride=1&time_start=%s&time_end=%s&accept=netcdf3&addLatLon=true";

    public static final String NCEP_ATMOS_DATA_CACHE_KEY = "ncep_atmos_data_%s:%s";

    public static final String[] DIRECTIONS = {
            "北风", "东北风", "东风", "东南风",
            "南风", "西南风", "西风", "西北风"
    };

    public static final int DEFAULT_ISOBARIC = 1000_00;

    public static final String ANALYSIS_RESULT_CACHE_KEY = "analysis_result_cache_key:";

    public static final String SYSTEM = "system";

    public static final String CUSTOM = "custom";

    public static final String NAN = "NaN";

}
