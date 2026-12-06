package cn.iocoder.meteorology.analysis.service;

import cn.hutool.core.date.DateField;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import cn.iocoder.meteorology.analysis.constant.AnalysisConstants;
import cn.iocoder.meteorology.analysis.enums.NCEPVarEnum;
import cn.iocoder.meteorology.analysis.model.WeatherDayAndTimeIndex;
import cn.iocoder.meteorology.analysis.model.WeatherForecastRequest;
import cn.iocoder.meteorology.analysis.model.WeatherForecastResult;
import cn.iocoder.meteorology.analysis.util.NetCDFMultiVariableReader;
import cn.iocoder.meteorology.common.config.MeteorologyConfig;
import cn.iocoder.meteorology.common.util.ThreadPoolFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.stream.Collectors;

import static cn.iocoder.meteorology.analysis.constant.AnalysisConstants.*;
import static cn.iocoder.meteorology.analysis.enums.WeatherModelPathEnum.ECMWF;
import static cn.iocoder.meteorology.analysis.enums.WeatherModelPathEnum.GFS;
import static cn.iocoder.meteorology.analysis.enums.WeatherModelPathEnum.GFS_WAVE;

/**
 * 天气预测服务（纯 Java，从原 WeatherForecastServiceImpl 抽取核心算法）。
 *
 * <p>保留：时间索引计算、未来日期推算、单点 NetCDF 读取、天气/降雨/风力/风向/雾情等业务算法、
 * THREDDS OPeNDAP 下载 URL 构建。去掉了 Spring 注入、Swagger、DTO 校验等框架耦合。</p>
 */
public class WeatherForecastService {

    private static final Logger log = LoggerFactory.getLogger(WeatherForecastService.class);

    private final ExecutorService executor;

    private final String threddsHost;

    public WeatherForecastService() {
        this(MeteorologyConfig.getThreddsHost());
    }

    public WeatherForecastService(String threddsHost) {
        this.threddsHost = threddsHost == null ? "" : threddsHost;
        this.executor = ThreadPoolFactory.createFixed("weather-forecast", 10, 100);
    }

    /**
     * 查询未来 5 天、每 3 小时一次的天气预测。
     */
    public List<WeatherForecastResult> queryWeatherForecast(WeatherForecastRequest query) {
        WeatherDayAndTimeIndex dayAndTimeIndex = this.calculateDayAndTimeIndex(query.getDate());
        String indexDate = dayAndTimeIndex.getIndexDate();
        String dataSource = query.getDataSource();
        if (!StrUtil.startWith(dataSource, GFS.getCode())) {
            return Collections.emptyList();
        }
        if (Objects.isNull(query.getHeight())) {
            query.setHeight(DEFAULT_ISOBARIC);
        }
        List<String> filenames = generateFSteps(dataSource, 5 * 8, 3);
        StringBuilder fileDirBuilder = new StringBuilder();
        fileDirBuilder.append(MeteorologyConfig.getNcepPath());
        if (StrUtil.isNotBlank(query.getCode())) {
            fileDirBuilder.append(CUSTOM).append(SPLIT).append(query.getCode()).append(SPLIT);
        }
        Set<String> queryParams = new HashSet<>();
        if (GFS.getCode().equals(dataSource)) {
            fileDirBuilder.append(String.format(GFS_CATALOG_TEMPLATE, indexDate))
                    .append(SPLIT).append(_18).append(SPLIT).append(ATMOS).append(SPLIT);
            queryParams = NCEP_ATMOS_PARAM_LIST;
        }
        if (GFS_WAVE.getCode().equals(dataSource)) {
            fileDirBuilder.append(String.format(GFS_CATALOG_TEMPLATE, indexDate))
                    .append(SPLIT).append(_18).append(SPLIT).append(WAVE).append(SPLIT)
                    .append(GRIDDED).append(SPLIT);
            queryParams = WEATHER_FORECAST_NCEP_WAVE_PARAMS;
        }

        final String basePath = fileDirBuilder.toString();
        final Set<String> finalQueryParams = queryParams;
        List<CompletableFuture<WeatherForecastResult>> futures = filenames.stream()
                .map(filename -> CompletableFuture.supplyAsync(() -> {
                    String filePath = basePath + filename;
                    Map<String, Float> stringFloatMap = new HashMap<>();
                    try {
                        if (GFS_WAVE.getCode().equals(dataSource)) {
                            stringFloatMap = NetCDFMultiVariableReader.readPointValuesByIndices(
                                    filePath, finalQueryParams, query.getLongitude(), query.getLatitude());
                        }
                        if (GFS.getCode().equals(dataSource)) {
                            stringFloatMap = NetCDFMultiVariableReader.readPointValues(
                                    filePath, finalQueryParams, query.getLongitude(), query.getLatitude(), query.getHeight());
                        }
                    } catch (Exception e) {
                        log.error("Read point values failed for file: {}", filePath, e);
                        return null;
                    }
                    if (MapUtil.isNotEmpty(stringFloatMap)) {
                        String timeIndex;
                        if (GFS.getCode().equals(dataSource)) {
                            timeIndex = filename.substring(filename.length() - 3);
                        } else {
                            timeIndex = filename.substring(filename.length() - 9, filename.length() - 6);
                        }
                        return this.buildOneRecordData(dataSource, stringFloatMap, indexDate, timeIndex);
                    }
                    return null;
                }, executor))
                .collect(Collectors.toList());

        List<WeatherForecastResult> resp = new ArrayList<>(32);
        try {
            CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
            for (CompletableFuture<WeatherForecastResult> future : futures) {
                WeatherForecastResult result = future.getNow(null);
                if (result != null) {
                    resp.add(result);
                }
            }
        } catch (Exception e) {
            log.error("Parallel processing failed", e);
        } finally {
            NetCDFMultiVariableReader.closeAllCachedFiles();
        }
        return resp;
    }

    /**
     * 查询单点当前时刻天气预测。
     */
    public WeatherForecastResult forecastLocation(WeatherForecastRequest query) {
        WeatherDayAndTimeIndex dayAndTimeIndex = this.calculateDayAndTimeIndex(query.getDate());
        String indexDate = dayAndTimeIndex.getIndexDate();
        if (Objects.isNull(query.getLatitude()) || Objects.isNull(query.getLongitude())) {
            throw new IllegalArgumentException("缺失经纬度坐标参数信息");
        }
        if (Objects.isNull(query.getHeight())) {
            query.setHeight(DEFAULT_ISOBARIC);
        }
        StringBuilder fileDirBuilder = new StringBuilder();
        fileDirBuilder.append(MeteorologyConfig.getNcepPath());
        if (StrUtil.isNotBlank(query.getCode())) {
            fileDirBuilder.append(CUSTOM).append(SPLIT).append(query.getCode()).append(SPLIT);
        }
        fileDirBuilder.append(String.format(GFS_CATALOG_TEMPLATE, indexDate))
                .append(SPLIT).append(_18).append(SPLIT).append(ATMOS).append(SPLIT);
        String timeIndex = this.getCurrentTimeIndex();
        String filepath = fileDirBuilder + String.format(NCEP_ATMOS_FILE_NAME_TEMPLATE, _18, timeIndex);
        log.info("获取某经纬度下气象信息，请求参数：{},加载缓存数据时间节点日期：{},当前时间节点时间索引值：{},当前坐标近似值：{}",
                JSONUtil.toJsonStr(query), indexDate, timeIndex, 1);
        if (StrUtil.isNotEmpty(timeIndex)) {
            Map<String, Float> dataByLatLon = new HashMap<>();
            try {
                dataByLatLon = NetCDFMultiVariableReader.readPointValues(filepath, NCEP_ATMOS_PARAM_LIST,
                        query.getLongitude(), query.getLatitude(), query.getHeight());
            } catch (Exception e) {
                log.error("parser error", e);
            } finally {
                NetCDFMultiVariableReader.closeAllCachedFiles();
            }
            if (MapUtil.isEmpty(dataByLatLon)) {
                log.info("暂未查询到数据");
                return null;
            }
            return this.buildOneRecordData(GFS.getCode(), dataByLatLon, indexDate, timeIndex);
        }
        return new WeatherForecastResult();
    }

    /**
     * 构建 THREDDS OPeNDAP 下载 URL（用于区域气象数据导出）。
     */
    public String forecastNCFile(WeatherForecastRequest query) {
        if (StrUtil.isBlank(query.getDataSource())) {
            throw new IllegalArgumentException("气象模型数据源类型不能为空");
        }
        if (Objects.isNull(query.getDate())) {
            throw new IllegalArgumentException("气象预测日期不能为空");
        }
        String region;
        if (StrUtil.isNotBlank(query.getStartLat()) && StrUtil.isNotBlank(query.getEndLat())
                && StrUtil.isNotBlank(query.getStartLon()) && StrUtil.isNotBlank(query.getEndLon())) {
            region = String.format(REGION_PARAM_TEMPLATE, query.getEndLat(), query.getStartLon(),
                    query.getEndLon(), query.getStartLat());
        } else {
            query.setStartLat(STARTLAT);
            query.setEndLat(ENDLAT);
            query.setStartLon(STARTLON);
            query.setEndLon(ENDLON);
            region = String.format(REGION_PARAM_TEMPLATE, query.getEndLat(), query.getStartLon(),
                    query.getEndLon(), query.getStartLat());
        }
        WeatherDayAndTimeIndex dayAndTimeIndex = this.calculateDayAndTimeIndex(query.getDate());
        DateTime indexDay = dayAndTimeIndex.getIndexDay();
        String indexDate = dayAndTimeIndex.getIndexDate();
        String indexTime = dayAndTimeIndex.getIndexTime();
        String format = DateUtil.format(indexDay, DatePattern.NORM_DATE_PATTERN);
        DateTime baseDate = DateUtil.parse(format + " 18:00:00", DatePattern.NORM_DATETIME_PATTERN);
        int add = Integer.parseInt(indexTime);
        Date finalDate = DateUtil.offsetHour(baseDate, add);
        String utcTime = DateUtil.format(finalDate, DatePattern.UTC_PATTERN);
        log.info("处理Time subset，其中日期：{}，时间索引下标：{},最终得到UTC 时间为：{}", indexDate, indexTime, utcTime);

        StringBuilder baseURL = new StringBuilder();
        if (GFS.getCode().equals(query.getDataSource())) {
            baseURL.append(threddsHost).append(NCEP_STR).append(SPLIT);
            if (StrUtil.isNotBlank(query.getCode())) {
                baseURL.append(CUSTOM).append(SPLIT).append(query.getCode()).append(SPLIT);
            }
            baseURL.append(String.format(GFS_CATALOG_TEMPLATE, indexDate)).append(SPLIT)
                    .append(_18).append(SPLIT).append(ATMOS).append(SPLIT)
                    .append(String.format(NCEP_ATMOS_FILE_NAME_TEMPLATE, _18, indexTime));
            String params = NCEP_ATMOS_PARAM_LIST.stream()
                    .map(param -> "var=" + param).collect(Collectors.joining("&"));
            if (StrUtil.isNotBlank(query.getVar())) {
                params = this.buildVarFilter(query.getVar());
            }
            String url = baseURL + "?" + params + region + String.format(REMAIN_PARAM, utcTime, utcTime);
            log.info("本次GFS-构建地址：{}", url);
            return url;
        }
        if (GFS_WAVE.getCode().equals(query.getDataSource())) {
            baseURL.append(threddsHost).append(NCEP_STR).append(SPLIT);
            if (StrUtil.isNotBlank(query.getCode())) {
                baseURL.append(CUSTOM).append(SPLIT).append(query.getCode()).append(SPLIT);
            }
            baseURL.append(String.format(GFS_CATALOG_TEMPLATE, indexDate)).append(SPLIT)
                    .append(_18).append(SPLIT).append(WAVE).append(SPLIT).append(GRIDDED).append(SPLIT)
                    .append(String.format(NCEP_WAVE_FILE_NAME_TEMPLATE, _18, indexTime));
            String params = NCEP_WAVE_PARAM_LIST.stream()
                    .map(param -> "var=" + param).collect(Collectors.joining("&"));
            if (StrUtil.isNotBlank(query.getVar())) {
                params = this.buildVarFilter(query.getVar());
            }
            String url = baseURL + "?" + params + region + String.format(REMAIN_PARAM, utcTime, utcTime);
            log.info("本次GFS-WAVE构建地址：{}", url);
            return url;
        }
        if (ECMWF.getCode().equals(query.getDataSource())) {
            baseURL.append(threddsHost).append(ECMWF_STR).append(SPLIT);
            if (StrUtil.isNotBlank(query.getCode())) {
                baseURL.append(CUSTOM).append(SPLIT).append(query.getCode()).append(SPLIT);
            }
            baseURL.append(FORECASTS).append(SPLIT).append(dayAndTimeIndex.getIndexDate())
                    .append(SPLIT).append(_18z).append(SPLIT).append(AIFS_SINGLE).append(SPLIT)
                    .append(_0p25).append(OPER).append(SPLIT)
                    .append(String.format(ECMWF_FILE_NAME_TEMPLATE, indexDate, indexTime));
            String params = NCEP_ATMOS_PARAM_LIST.stream()
                    .map(param -> "var=" + param).collect(Collectors.joining("&"));
            if (StrUtil.isNotBlank(query.getVar())) {
                params = this.buildVarFilter(query.getVar());
            }
            String url = baseURL + "?" + params + REGION_CHINA_PARAM + String.format(REMAIN_PARAM, utcTime, utcTime);
            log.info("本次ECMWF-构建地址：{}", url);
            return url;
        }
        return "";
    }

    public String buildVarFilter(String var) {
        String[] split = var.split(",");
        return Arrays.stream(split)
                .map(param -> "var=" + NCEPVarEnum.getCodeByName(param))
                .collect(Collectors.joining("&"));
    }

    private WeatherDayAndTimeIndex calculateDayAndTimeIndex(Date queryDate) {
        WeatherDayAndTimeIndex result = new WeatherDayAndTimeIndex();
        if (Objects.isNull(queryDate)) {
            queryDate = DateUtil.date();
        }
        DateTime date = DateUtil.date(LocalDate.now().atTime(LocalTime.MIN));
        boolean sameDay = DateUtil.isSameDay(queryDate, date);
        int hoursToAdd = DateUtil.hour(queryDate, true);
        String indexDate;
        String indexTime;
        DateTime indexDay;
        if (sameDay) {
            indexDay = DateUtil.date(LocalDate.now().minusDays(1).atTime(LocalTime.MIN));
            indexDate = DateUtil.format(indexDay, DatePattern.PURE_DATE_PATTERN);
            indexDay = DateUtil.offset(indexDay, DateField.HOUR_OF_DAY, hoursToAdd);
            int hour = DateUtil.hour(indexDay, true);
            indexTime = String.format("%03d", hour <= 2 ? 0 : hour - 2);
        } else {
            indexDay = DateUtil.offsetDay(queryDate, -1);
            indexDate = DateUtil.format(indexDay, DatePattern.PURE_DATE_PATTERN);
            if (queryDate.before(date)) {
                int hour = DateUtil.hour(indexDay, true);
                indexTime = String.format("%03d", hour <= 2 ? 0 : hour - 2);
            } else {
                indexDay = DateUtil.offsetDay(DateUtil.date(), -1);
                indexDate = DateUtil.format(indexDay, DatePattern.PURE_DATE_PATTERN);
                long diffHours = DateUtil.between(date, queryDate, DateUnit.HOUR);
                if (diffHours < 120) {
                    indexTime = String.format("%03d", diffHours <= 2 ? 0 : diffHours - 2);
                } else {
                    indexTime = String.format("%03d", this.calculateIndex(Integer.parseInt(String.valueOf(diffHours)) - 2));
                }
            }
        }
        result.setIndexTime(indexTime);
        result.setIndexDate(indexDate);
        result.setIndexDay(indexDay);
        return result;
    }

    /**
     * 计算近似索引值：120 以内直接返回，超过后按步长 3 递增，最大 168。
     */
    public int calculateIndex(int diffHours) {
        if (diffHours <= 120) {
            return diffHours;
        }
        int steps = (diffHours - 120) / 3;
        int index = 120 + Math.min(steps, 16) * 3;
        return Math.min(index, 168);
    }

    private Float formatNaN(Float value) {
        if (value == null) {
            return 0.0f;
        }
        if (NAN.equals(String.valueOf(value))) {
            return 0.0f;
        }
        return value;
    }

    private WeatherForecastResult buildOneRecordData(String dataSource, Map<String, Float> weatherMap,
                                                     String date, String timeIndex) {
        WeatherForecastResult one = this.calculateWeatherForecastDate(date, timeIndex);
        if (one == null) {
            one = new WeatherForecastResult();
        }
        if (GFS_WAVE.getCode().equals(dataSource)) {
            one.setWind(String.format("%5.2f", this.formatNaN(weatherMap.getOrDefault(NCEP_WAVE_WIND_SPEED, 0.0f))));
            one.setWindDirection(this.getWindDirection(
                    this.formatNaN(weatherMap.get(NCEP_WAVE_U_WIND)),
                    this.formatNaN(weatherMap.get(NCEP_WAVE_V_WIND))));
            one.setWave(this.formatNaN(weatherMap.getOrDefault(NCEP_WAVE_WIND_HEIGHT, 0.0f)) + "m");
            one.setSwell(this.formatNaN(weatherMap.getOrDefault(NCEP_WAVE_WAVE_HEIGHT, 0.0f)) + "m");
            one.setCycle(this.formatNaN(weatherMap.getOrDefault(NCEP_WAVE_PRIMARY_WAVE_MEAN_PERIOD, 0.0f)) + "s");
            return one;
        }
        boolean hasRain = false;
        boolean hasSnow = false;
        if (StrUtil.equals("1.0", this.formatNaN(weatherMap.getOrDefault(NCEP_ATMOS_CATEGORICAL_RAIN, 0.0f)).toString())) {
            hasRain = true;
        }
        if (StrUtil.equals("1.0", this.formatNaN(weatherMap.getOrDefault(NCEP_ATMOS_CATEGORICAL_SNOW, 0.0f)).toString())) {
            hasSnow = true;
        }
        one.setWeather(this.calculateWeather(this.formatNaN(weatherMap.get(NCEP_ATMOS_CLOUD))));
        one.setTemperature(this.calculateTemperature(this.formatNaN(weatherMap.get(NCEP_ATMOS_TEMPERATURE))));
        one.setWind(String.format("%5.2f", this.formatNaN(weatherMap.getOrDefault(NCEP_ATMOS_WIND_SPEED, 0.0f))));
        one.setHumidity(this.formatNaN(weatherMap.get(NCEP_ATMOS_RELATIVE_HUMIDITY_ABOVE_GROUND)) + "%");
        one.setVisibility(this.formatNaN(weatherMap.get(NCEP_ATMOS_VISIBILITY)) + "m");
        one.setGust(this.speedToLevel(this.formatNaN(weatherMap.getOrDefault(NCEP_ATMOS_WIND_SPEED, 0.0f))) + "级");
        one.setWindDirection(this.getWindDirection(
                this.formatNaN(weatherMap.get(NCEP_ATMOS_U_WIND)),
                this.formatNaN(weatherMap.get(NCEP_ATMOS_V_WIND))));
        Float ap = this.formatNaN(weatherMap.getOrDefault(NCEP_ATMOS_TOTAL_RAIN, 0.0f));
        one.setRain(String.valueOf(ap));
        String rainLevel = this.calculateRainLevel(ap, hasRain, hasSnow);
        if (StrUtil.isNotBlank(rainLevel)) {
            one.setWeather(rainLevel);
        }
        if (hasSnow) {
            one.setSnow(rainLevel);
        }
        Map<String, Object> otherMap = new HashMap<>();
        otherMap.put(NCEPVarEnum.NCEP_ATMOS_CAPE.getName(), this.formatNaN(weatherMap.getOrDefault(NCEP_ATMOS_CAPE, 0.0f)));
        otherMap.put(NCEPVarEnum.NCEP_ATMOS_DEWPOINT_TEMPERATURE.getName(), this.formatNaN(weatherMap.getOrDefault(NCEP_ATMOS_DEWPOINT_TEMPERATURE, 0.0f)));
        otherMap.put(NCEPVarEnum.NCEP_ATMOS_VISIBILITY.getName(), this.formatNaN(weatherMap.get(NCEP_ATMOS_VISIBILITY)));
        otherMap.put(NCEPVarEnum.NCEP_ATMOS_RELATIVE_HUMIDITY_ISO.getName(), this.formatNaN(weatherMap.get(NCEPVarEnum.NCEP_ATMOS_RELATIVE_HUMIDITY_ISO.getCode())));
        otherMap.put(NCEPVarEnum.NCEP_ATMOS_CLOUD.getName(), this.formatNaN(weatherMap.getOrDefault(NCEPVarEnum.NCEP_ATMOS_CLOUD.getCode(), 0.0f)));
        otherMap.put(NCEPVarEnum.NCEP_ATMOS_APCP.getName(), this.formatNaN(weatherMap.getOrDefault(NCEPVarEnum.NCEP_ATMOS_APCP.getCode(), 0.0f)));
        otherMap.put(NCEPVarEnum.NCEP_ATMOS_U_WIND.getName(), this.formatNaN(weatherMap.getOrDefault(NCEPVarEnum.NCEP_ATMOS_U_WIND.getCode(), 0.0f)));
        otherMap.put(NCEPVarEnum.NCEP_ATMOS_V_WIND.getName(), this.formatNaN(weatherMap.getOrDefault(NCEPVarEnum.NCEP_ATMOS_V_WIND.getCode(), 0.0f)));
        otherMap.put(NCEPVarEnum.NCEP_ATMOS_WIND_SPEED.getName(), this.formatNaN(weatherMap.getOrDefault(NCEPVarEnum.NCEP_ATMOS_WIND_SPEED.getCode(), 0.0f)));
        otherMap.put(NCEPVarEnum.NCEP_ATMOS_CFRZR.getName(), this.formatNaN(weatherMap.getOrDefault(NCEPVarEnum.NCEP_ATMOS_CFRZR.getCode(), 0.0f)));
        one.setOthers(otherMap);
        return one;
    }

    public WeatherForecastResult calculateWeatherForecastDate(String date, String timeIndex) {
        try {
            DateTime inputDate = DateUtil.parse(date, DatePattern.PURE_DATE_PATTERN);
            inputDate = DateUtil.offsetDay(inputDate, 1);
            int hoursToAdd = Integer.parseInt(timeIndex);
            DateTime targetDateTime = DateUtil.offsetHour(inputDate, hoursToAdd);
            WeatherForecastResult dto = new WeatherForecastResult();
            dto.setDate(targetDateTime.toString("M月d日"));
            dto.setWeek(DateUtil.dayOfWeekEnum(targetDateTime).toChinese("周"));
            dto.setHour(targetDateTime.toString("HH"));
            return dto;
        } catch (Exception e) {
            log.error("日期格式错误", e);
        }
        return null;
    }

    /**
     * 获取当前时间对应的 3 小时时间段索引，如 "009"。
     */
    public String getCurrentTimeIndex() {
        LocalTime now = LocalTime.now();
        int hour = now.getHour();
        int timeBlock = hour / 3;
        return String.format("%03d", timeBlock * 3);
    }

    private String calculateWeather(Float cloudiness) {
        if (cloudiness <= 30.0) {
            return "晴天";
        } else if (cloudiness <= 70.0) {
            return "多云";
        } else {
            return "阴天";
        }
    }

    /**
     * 根据降水量和天气类型判断天气现象。
     */
    public String calculateRainLevel(Float precipitation, Boolean hasRain, Boolean hasSnow) {
        if (precipitation == null || precipitation < 0.1) {
            return "";
        }
        if (hasRain != null && hasRain && hasSnow != null && hasSnow) {
            return "雨夹雪";
        }
        if (hasRain != null && hasRain) {
            if (precipitation <= 10.0) return "小雨";
            else if (precipitation <= 25.0) return "中雨";
            else if (precipitation <= 50.0) return "大雨";
            else if (precipitation <= 100.0) return "暴雨";
            else if (precipitation <= 250.0) return "大暴雨";
            else return "特大暴雨";
        }
        if (hasSnow != null && hasSnow) {
            if (precipitation <= 2.4) return "小雪";
            else if (precipitation <= 4.9) return "中雪";
            else if (precipitation <= 9.9) return "大雪";
            else return "暴雪";
        }
        return "";
    }

    /**
     * 根据能见度值判断雾情等级。
     */
    public String calculateFogLevel(Float visibility) {
        if (visibility < 200) {
            return "强浓雾（红色预警）";
        } else if (visibility < 500) {
            return "浓雾（橙色预警）";
        } else if (visibility < 1000) {
            return "大雾（黄色预警）";
        } else if (visibility < 10000) {
            return "轻雾";
        } else {
            return "";
        }
    }

    private String calculateTemperature(Float kelvin) {
        return String.format("%.1f℃", kelvin - 273.15f);
    }

    /**
     * 计算风向角度并转换为中文描述。
     */
    public String getWindDirection(double u, double v) {
        double degrees = calculateWindDirection(u, v);
        return convertToDirection(degrees);
    }

    private double calculateWindDirection(double u, double v) {
        double degrees = (270 - Math.toDegrees(Math.atan2(v, u))) % 360;
        return degrees < 0 ? degrees + 360 : degrees;
    }

    private String convertToDirection(double degrees) {
        int index = (int) Math.round((degrees % 360) / 45) % 8;
        return DIRECTIONS[index];
    }

    /**
     * 生成 fXXX 的步长列表。
     */
    public List<String> generateFSteps(String dataSource, int totalSteps, int increment) {
        List<String> steps = new ArrayList<>();
        for (int i = 0; i <= totalSteps * increment; i += increment) {
            String format = String.format("%03d", i);
            if (GFS.getCode().equals(dataSource)) {
                steps.add(String.format(NCEP_ATMOS_FILE_NAME_TEMPLATE, _18, format));
            }
            if (GFS_WAVE.getCode().equals(dataSource)) {
                steps.add(String.format(NCEP_WAVE_FILE_NAME_TEMPLATE, _18, format));
            }
        }
        return steps;
    }

    /**
     * 根据风速(m/s)计算蒲福风力等级。
     */
    public int speedToLevel(double windSpeed) {
        if (windSpeed < 0) {
            throw new IllegalArgumentException("风速不能为负数");
        }
        if (windSpeed <= 0.2) return 0;
        if (windSpeed <= 1.5) return 1;
        if (windSpeed <= 3.3) return 2;
        if (windSpeed <= 5.4) return 3;
        if (windSpeed <= 7.9) return 4;
        if (windSpeed <= 10.7) return 5;
        if (windSpeed <= 13.8) return 6;
        if (windSpeed <= 17.1) return 7;
        if (windSpeed <= 20.7) return 8;
        if (windSpeed <= 24.4) return 9;
        if (windSpeed <= 28.4) return 10;
        if (windSpeed <= 32.6) return 11;
        if (windSpeed <= 36.9) return 12;
        if (windSpeed <= 41.4) return 13;
        if (windSpeed <= 46.1) return 14;
        if (windSpeed <= 50.9) return 15;
        if (windSpeed <= 56.0) return 16;
        return 17;
    }

    public void shutdown() {
        executor.shutdown();
    }

}
