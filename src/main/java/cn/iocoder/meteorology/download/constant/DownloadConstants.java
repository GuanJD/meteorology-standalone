package cn.iocoder.meteorology.download.constant;

import java.util.Arrays;
import java.util.List;

/**
 * 下载模块常量（从原 DownloadConstant 抽取）。
 */
public final class DownloadConstants {

    private DownloadConstants() {
    }

    /****************************** JOB **************************************/
    public static final String DOWNLOAD_STRATEGY = "download-strategy:";

    public static final String DOWNLOAD_STRATEGY_GROUP = "download";

    public static final String TASK_PROPERTIES = "properties";

    /** 生效 */
    public static final String ENABLE = "0";

    /** 失效 */
    public static final String DISABLE = "1";

    /** 成功 */
    public static final String SUCCESS = "0";

    /** 失败 */
    public static final String FAIL = "1";

    /** 待执行 */
    public static final String PENDING = "2";

    /** 执行中 */
    public static final String RUNNING = "3";

    /** 默认 */
    public static final String MISFIRE_DEFAULT = "0";

    /** 立即触发执行 */
    public static final String MISFIRE_IGNORE_MISFIRES = "1";

    /** 触发一次执行 */
    public static final String MISFIRE_FIRE_AND_PROCEED = "2";

    /** 不触发立即执行 */
    public static final String MISFIRE_DO_NOTHING = "3";

    /************************************ NCEP *********************************/
    public static final String NCEP_DOWNLOAD_HOST = "https://nomads.ncep.noaa.gov";

    public static final String NCEP_DOWNLOAD_NORMAL_HOST = "https://nomads.ncep.noaa.gov/cgi-bin/filter_gfs_0p25.pl";

    public static final String NCEP_WAVE_GRIB_BASE_HOST = "https://nomads.ncep.noaa.gov/cgi-bin/filter_gfswave.pl";

    public static final String ECMWF_DOWNLOAD_HOST = "https://data.ecmwf.int";

    public static final String NCEP_HTTP_BASE_HOST = "https://nomads.ncep.noaa.gov/pub/data/nccf/com/gfs/prod/";

    public static final String NCEP_GFS_PARAMS_QUERY_HOST = "https://nomads.ncep.noaa.gov/gribfilter.php?ds=gfs_0p25";

    public static final String NCEP_WAVE_PARAMS_QUERY_HOST = "https://nomads.ncep.noaa.gov/gribfilter.php?ds=gfswave";

    public static final String NCEP_GFS_PARAMS_CACHE_KEY = "ncep-gfs-params-cache-key";

    public static final String NCEP_WAVE_PARAMS_CACHE_KEY = "ncep-wave-params-cache-key";

    public static final List<String> NCEP_GFS_LEVEL_LIST = Arrays.asList(
            "surface", "10 mb", "70 mb", "250 mb", "500 mb", "700 mb", "850 mb", "1000 mb");

    public static final List<String> NCEP_WAVE_LEVEL_LIST = Arrays.asList(
            "surface", "1 in sequence", "2 in sequence", "3 in sequence");

    /** ECMWF AIFS 下载地址模板。 */
    public static final String ECMWF_CONNECT_TEMPLATE =
            "https://data.ecmwf.int/forecasts/%s/%s/aifs-single/%s/oper/%s-%sh-oper-fc.grib2";

    public static final String NCEP_ATMOS_HTTP_CONNECT_TEMPLATE =
            "https://nomads.ncep.noaa.gov/pub/data/nccf/com/gfs/prod/gfs.%s/18/atmos/gfs.t18z.pgrb2.0p25.f000";

    public static final String NCEP_ATMOS_OPENDAP_CONNECT_TEMPLATE =
            "https://nomads.ncep.noaa.gov/dods/gfs_0p25/gfs%s/gfs_0p25_00z.info";

    public static final String NCEP_ATMOS_GRIB_CONNECT_TEMPLATE =
            "https://nomads.ncep.noaa.gov/cgi-bin/filter_gfs_0p25.pl?dir=/gfs.%s/00/atmos&file=gfs.t00z.pgrb2.0p25.anl&all_var=on&all_lev=on";

    public static final String NCEP_WAVE_HTTP_CONNECT_TEMPLATE =
            "https://nomads.ncep.noaa.gov/pub/data/nccf/com/gfs/prod/gfs.%s/18/wave/gridded/gfswave.t18z.global.0p25.f000.grib2";

    public static final String NCEP_WAVE_OPENDAP_CONNECT_TEMPLATE =
            "https://nomads.ncep.noaa.gov/dods/gfs_0p25/gfs%s/gfs_0p25_18z.info";

    public static final String NCEP_WAVE_GRIB_CONNECT_NO_FILTER_TEMPLATE =
            "https://nomads.ncep.noaa.gov/cgi-bin/filter_gfswave.pl?dir=/gfs.%s/%s/wave/gridded&file=gfswave.t%sz.global.0p25.f%s.grib2";

    public static final String NCEP_GRIB_CONNECT_TEMPLATE =
            "https://nomads.ncep.noaa.gov/cgi-bin/filter_gfs_0p25.pl?dir=/gfs.%s/18/atmos&file=gfs.t18z.pgrb2.0p25.anl&all_var=on&all_lev=on";

    public static final String NCEP_WAVE_GRIB_CONNECT_TEMPLATE =
            "https://nomads.ncep.noaa.gov/cgi-bin/filter_gfswave.pl?dir=/gfs.%s/18/wave/gridded&file=gfswave.t18z.global.0p25.f000.grib2&all_var=on&all_lev=on";

    public static final String NCEP_ATMOS_GRIB_CONNECT_NO_FILTER_TEMPLATE =
            "https://nomads.ncep.noaa.gov/cgi-bin/filter_gfs_0p25.pl?dir=/gfs.%s/%s/atmos&file=gfs.t%sz.pgrb2.0p25.f%s";

    public static final String NCEP_ATMOS_HTTPS_FILE_TEMPLATE = "gfs.t%sz.pgrb2.0p25.f%s";

    public static final String NCEP_WAVE_HTTPS_FILE_TEMPLATE = "gfswave.t%sz.global.0p25.f%s.grib2";

    public static final String ECMWF_ATMOS_HTTPS_FILE_TEMPLATE = "%s-%sh-oper-fc.grib2";

    public static final String NCEP_WAVE_GRIB_FILE_TEMPLATE = "gfswave.t%sz.global.0p25.f%s.grib2";

    public static final String NCEP_HTTPS_DATE_TEMPLATE = "gfs.%s";

    public static final String ATMOS = "atmos";

    public static final String WAVE = "wave";

    public static final String GFS = "gfs";

    public static final String _0P25 = "0p25";

    public static final String DIR_ = "dir";

    public static final String FILE = "file";

    public static final String _0 = "0";

    public static final String CYCLE_00 = "00";

    public static final String CYCLE_06 = "06";

    public static final String CYCLE_12 = "12";

    public static final String CYCLE_18 = "18";

    public static final String MMSS_ZERO = "0000";

    public static final String COUNT_ZERO = "000";

    public static final String VAR_ = "var_";

    public static final String LEV_ = "lev_";

    public static final String CONCAT_DIR = "?dir=";

    public static final String CONCAT_FILE = "&file=";

    public static final String Z = "z";

    public static final String SPLIT = "/";

    public static final String ALL_VAR_ON = "all_var=on";

    public static final String ALL_LEV_ON = "all_lev=on";

    public static final String TIME_ZONE_FORMAT = "t%%z";

    public static final String FORECASTS = "forecasts";

    public static final String AIFS_SINGLE = "aifs-single";

    public static final String GRIDDED = "gridded";

    public static final String OPER = "oper";

    public static final String subregion = "subregion";

    public static final String toplat = "toplat";

    public static final String bottomlat = "bottomlat";

    public static final String leftlon = "leftlon";

    public static final String rightlon = "rightlon";

    public static final String PARAMETERS = "Parameters";

    public static final String LEVELS = "Levels";

    public static final String REGIONS = "Regions";

    public static final String PARAM_TEMPLATE_NAME = "参数模板.xlsx";

    public static final String PARAM_PARAM_OPERATE_DESP = "操作说明：保留本次需要下载的参数，删除不需要下载的参数";

    public static final String PARAM_REGION_OPERATE_DESP = "操作说明：请按要求填写区域的经纬度坐标位置";

    public static final String SYSTEM = "system";

    public static final String CUSTOM = "custom";

}
