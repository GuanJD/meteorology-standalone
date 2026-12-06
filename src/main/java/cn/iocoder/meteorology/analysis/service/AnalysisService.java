package cn.iocoder.meteorology.analysis.service;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.date.DateField;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.SecureUtil;
import cn.hutool.poi.excel.ExcelWriter;
import cn.hutool.poi.excel.ExcelUtil;
import cn.iocoder.meteorology.analysis.constant.AnalysisConstants;
import cn.iocoder.meteorology.analysis.enums.AnalysisExecuteStatusEnum;
import cn.iocoder.meteorology.analysis.enums.NCEPVarEnum;
import cn.iocoder.meteorology.analysis.model.AnalysisResult;
import cn.iocoder.meteorology.analysis.model.AnalysisStrategy;
import cn.iocoder.meteorology.analysis.model.AnalysisTask;
import cn.iocoder.meteorology.analysis.model.FilterRule;
import cn.iocoder.meteorology.analysis.model.SubRegion;
import cn.iocoder.meteorology.analysis.util.WeatherDataParser;
import cn.iocoder.meteorology.common.config.MeteorologyConfig;
import cn.iocoder.meteorology.common.util.BooleanExpressionEvaluator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static cn.iocoder.meteorology.analysis.constant.AnalysisConstants.*;
import static cn.iocoder.meteorology.download.constant.DownloadConstants.CYCLE_18;
import static cn.iocoder.meteorology.download.constant.DownloadConstants.ECMWF_ATMOS_HTTPS_FILE_TEMPLATE;
import static cn.iocoder.meteorology.download.constant.DownloadConstants.MMSS_ZERO;
import static cn.iocoder.meteorology.download.constant.DownloadConstants.NCEP_ATMOS_HTTPS_FILE_TEMPLATE;
import static cn.iocoder.meteorology.download.constant.DownloadConstants.NCEP_WAVE_HTTPS_FILE_TEMPLATE;
import static cn.iocoder.meteorology.download.constant.DownloadConstants.Z;
import static cn.iocoder.meteorology.download.enums.StrategyModelType.ECMWF_AIFS;
import static cn.iocoder.meteorology.download.enums.StrategyModelType.NCEP_GFS;
import static cn.iocoder.meteorology.download.enums.StrategyModelType.NCEP_WAVE;

/**
 * 气象数据分析服务（纯 Java，从原 AnalysisStrategyServiceImpl 抽取核心逻辑）。
 *
 * <p>保留：任务参数组装、文件筛选、NetCDF 区域数据过滤、过滤规则链式计算、Excel 报告生成。
 * 去掉了 Controller、DO/Mapper、租户、缓存、用户 API、操作日志等 yudao 框架耦合。</p>
 */
public class AnalysisService {

    private static final Logger log = LoggerFactory.getLogger(AnalysisService.class);

    public final Pattern datePattern = Pattern.compile("gfs.(\\d{8})");

    public final Pattern timePattern = Pattern.compile("\\.f(\\d+)(?=\\.|$)");

    /**
     * 根据策略构建分析任务（等价于原 executeQuery 中的组装逻辑）。
     */
    public AnalysisTask buildTask(AnalysisStrategy strategy) {
        List<FilterRule> filterRules = strategy.getFilterRuleList();
        SubRegion subRegion = strategy.getSubRegion();
        List<Date> dateList = strategy.getFilterTime();
        String modelType = strategy.getModelType();

        List<String> filterFile = this.getFilterFile(modelType, dateList);
        log.info("待分析的文件集为：{}", filterFile);

        AnalysisTask task = new AnalysisTask();
        task.setAnalysisId(strategy.getId());
        task.setExcelFileName(strategy.getStrategyName());
        task.setModelType(modelType);
        task.setFilterFile(filterFile);
        task.setFilterRule(filterRules);
        task.setCode(SecureUtil.md5(modelType + strategy.getId()));
        this.buildSubregion(subRegion, task);
        task.setVars(Convert.toStrArray(this.buildVars(modelType, filterRules)));
        return task;
    }

    /**
     * 执行单个分析任务：过滤文件、匹配坐标、生成 Excel。
     */
    public AnalysisResult processSingleTask(AnalysisTask task) {
        AnalysisResult result = new AnalysisResult();
        try {
            Map<String, Map<String, Float>> matchedMap = new HashMap<>();
            log.info("2-任务:{}已进入异步线程，开始分析...", task.getAnalysisId());
            List<String> filterFile = task.getFilterFile();
            filterFile.forEach(f -> this.processSingleFile(task, f, matchedMap));

            log.info("符合条件的坐标点个数：{}", matchedMap.size());
            result.setMatchedMap(matchedMap);
            if (CollectionUtil.isEmpty(matchedMap.values())) {
                result.setExecuteStatus(AnalysisExecuteStatusEnum.NO_DATA.getCode());
                return result;
            }
            String excelPath = this.writeExcel(task, matchedMap);
            result.setExcelPath(excelPath);
            result.setExecuteStatus(AnalysisExecuteStatusEnum.HAVE_DATA.getCode());
            log.info("写入excel完成....{}", task.getCode());
            return result;
        } catch (Exception e) {
            log.error("Process task failed", e);
            result.setExecuteStatus(AnalysisExecuteStatusEnum.NO_DATA.getCode());
            result.setErrorMessage(e.getMessage());
            return result;
        }
    }

    private void processSingleFile(AnalysisTask task, String file, Map<String, Map<String, Float>> matchedMap) {
        WeatherDataParser parser;
        try {
            parser = new WeatherDataParser(file);
        } catch (IOException e) {
            log.error("parser error:", e);
            return;
        }
        try (WeatherDataParser closeable = parser) {
            Map<String, Map<String, Float>> data;
            try {
                data = closeable.getWeatherDataInBoundingBox(LAT, LON, task.getVars(),
                        Float.parseFloat(task.getStartLat()), Float.parseFloat(task.getEndLat()),
                        Float.parseFloat(task.getStartLon()), Float.parseFloat(task.getEndLon()));
            } catch (IOException e) {
                log.error("parser data error:", e);
                return;
            }
            if (MapUtil.isEmpty(data)) {
                log.error("parser data is null:{}", file);
                return;
            }
            long time = this.resolveTime(file);
            data.forEach((k, v) -> {
                Map<String, Float> vars = new HashMap<>();
                StringBuilder compare = new StringBuilder();
                TreeMap<String, Float> sortMap = new TreeMap<>(v);
                sortMap.forEach((k1, v1) -> {
                    if (Objects.equals(Float.NaN, v1)) {
                        return;
                    }
                    task.getFilterRule().stream()
                            .sorted(Comparator.comparingInt(FilterRule::getIndex))
                            .forEach(rule -> {
                                String var = NCEPVarEnum.getCodeByName(rule.getCode()) + ":" + time;
                                String varData = k1 + ":" + time;
                                String related = StrUtil.isEmpty(rule.getRelated()) ? "0" : rule.getRelated();
                                String finalRelated = StrUtil.equals("1", related) ? " && " : " || ";
                                if (StrUtil.equals(varData, var)) {
                                    boolean flag = this.compareFilterRule(rule, v1);
                                    vars.put(var, v1);
                                    compare.append(flag).append(finalRelated);
                                }
                            });
                });
                String compareValue = compare.toString().trim();
                if (compareValue.endsWith("&&") || compareValue.endsWith("||")) {
                    compareValue = compareValue.substring(0, compareValue.length() - 2);
                }
                if (this.compareRule(compareValue) && MapUtil.isNotEmpty(vars)) {
                    matchedMap.put(k, vars);
                }
            });
        } catch (IOException e) {
            log.warn("关闭文件失败: {}", file, e);
        }
    }

    private long resolveTime(String file) {
        DateTime baseDate = new DateTime();
        Date finalDate = new Date();
        Matcher dateMatcher = datePattern.matcher(file);
        if (dateMatcher.find()) {
            baseDate = DateUtil.parse(dateMatcher.group(1) + "180000", DatePattern.PURE_DATETIME_PATTERN);
        }
        Matcher timeMatcher = timePattern.matcher(file);
        if (timeMatcher.find()) {
            int add = Integer.parseInt(timeMatcher.group(1));
            finalDate = DateUtil.offsetHour(baseDate, add + 8);
        }
        return finalDate.getTime();
    }

    private String writeExcel(AnalysisTask task, Map<String, Map<String, Float>> matchedMap) {
        String excelPath = MeteorologyConfig.getUploadPath() + SPLIT + task.getCode() + SPLIT
                + task.getExcelFileName() + ".xlsx";
        File file = new File(excelPath);
        if (file.exists()) {
            FileUtil.del(excelPath);
        }
        Map.Entry<String, Map<String, Float>> firstEntry = matchedMap.entrySet().iterator().next();
        TreeMap<String, Float> treeMap = new TreeMap<>(firstEntry.getValue());
        LinkedHashSet<String> sortHeaders = treeMap.keySet().stream()
                .map(s -> s.split(":")[0]).collect(Collectors.toCollection(LinkedHashSet::new));

        List<String> hs = new ArrayList<>();
        hs.add(0, "区域坐标位置");
        hs.add(1, "日期");
        Map<String, NCEPVarEnum> nameMap = NCEPVarEnum.CODE_MAP;
        Map<String, Integer> headerIndex = new HashMap<>();
        for (String sortHeader : sortHeaders) {
            NCEPVarEnum ncepVarEnum = nameMap.get(sortHeader);
            if (ncepVarEnum == null) {
                hs.add(sortHeader);
            } else {
                hs.add(ncepVarEnum.getCnDescription() + "( " + ncepVarEnum.getUnit() + " )");
            }
            headerIndex.put(sortHeader, hs.size() - 1);
        }

        try (ExcelWriter writer = ExcelUtil.getWriter(excelPath)) {
            writer.writeHeadRow(hs);
            matchedMap.forEach((k, v) -> {
                List<String> data = new ArrayList<>(headerIndex.size());
                String next = v.keySet().iterator().next();
                data.add(0, k);
                String time = next.split(":")[1];
                String dateStr = DateUtil.format(DateUtil.date(Long.parseLong(time)), DatePattern.NORM_DATETIME_PATTERN);
                data.add(1, dateStr);
                TreeMap<String, Float> sortMap = new TreeMap<>(v);
                sortMap.forEach((k1, v1) -> {
                    String var = k1.split(":")[0];
                    if (headerIndex.containsKey(var)) {
                        data.add(String.valueOf(v1));
                    }
                });
                writer.writeRow(data);
            });
            for (int i = 0; i < hs.size(); i++) {
                writer.setColumnWidth(i, 30);
            }
            writer.setRowHeight(0, 20);
        }
        return excelPath;
    }

    /**
     * 链式判断结果，如 "true && false || true"。
     */
    public boolean compareRule(String value) {
        if (StrUtil.isBlank(value)) {
            return false;
        }
        return BooleanExpressionEvaluator.evaluate(value);
    }

    public boolean compareFilterRule(FilterRule filterRule, Float value) {
        if (filterRule == null || filterRule.getCondition() == null || filterRule.getValue() == null) {
            return false;
        }
        try {
            float ruleValue = Float.parseFloat(filterRule.getValue());
            int compareResult = Float.compare(value, ruleValue);
            String condition = filterRule.getCondition().toLowerCase();
            switch (condition) {
                case "3":
                    return compareResult == 0;
                case "4":
                    return compareResult != 0;
                case "5":
                    return compareResult > 0;
                case "6":
                    return compareResult >= 0;
                case "7":
                    return compareResult < 0;
                case "8":
                    return compareResult <= 0;
                case "1":
                    return String.valueOf(value).contains(filterRule.getValue());
                case "2":
                    return !String.valueOf(value).contains(filterRule.getValue());
                default:
                    throw new IllegalArgumentException("不支持的比较条件: " + condition);
            }
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("过滤值不是有效的数字格式: " + filterRule.getValue());
        }
    }

    public List<String> buildVars(String modelType, List<FilterRule> filterRules) {
        if (NCEP_WAVE.getCode().equals(modelType)) {
            return filterRules.stream()
                    .map(FilterRule::getCode)
                    .map(NCEPVarEnum::getCodeByName)
                    .filter(r -> NCEP_WAVE_PARAM_LIST.contains(r))
                    .collect(Collectors.toList());
        }
        if (NCEP_GFS.getCode().equals(modelType)) {
            return filterRules.stream()
                    .map(FilterRule::getCode)
                    .map(NCEPVarEnum::getCodeByName)
                    .filter(r -> NCEP_ATMOS_PARAM_LIST.contains(r))
                    .collect(Collectors.toList());
        }
        return NCEP_WAVE_PARAM_LIST;
    }

    /**
     * 构建区域。
     */
    public void buildSubregion(SubRegion subRegion, AnalysisTask analysisTask) {
        if (Objects.isNull(subRegion)) {
            return;
        }
        if (StrUtil.isNotBlank(subRegion.getTopLat())) {
            analysisTask.setEndLat(subRegion.getTopLat());
        }
        if (StrUtil.isNotBlank(subRegion.getBottomLat())) {
            analysisTask.setStartLat(subRegion.getBottomLat());
        }
        if (StrUtil.isNotBlank(subRegion.getLeftLon())) {
            analysisTask.setStartLon(subRegion.getLeftLon());
        }
        if (StrUtil.isNotBlank(subRegion.getRightLon())) {
            analysisTask.setEndLon(subRegion.getRightLon());
        }
    }

    public List<String> getFilterFile(String modelType, List<Date> dateList) {
        if (CollectionUtil.isEmpty(dateList)) {
            dateList = new ArrayList<>();
            Date endDate = DateUtil.date();
            Date startDate = DateUtil.offsetDay(endDate, -5);
            dateList.add(startDate);
            dateList.add(endDate);
        }
        Date startDate = Date.from(
                dateList.get(0).toInstant()
                        .atZone(ZoneId.systemDefault())
                        .toLocalDate()
                        .minusDays(1)
                        .atStartOfDay(ZoneId.systemDefault())
                        .toInstant()
        );
        Date endDate = Date.from(
                dateList.get(1).toInstant()
                        .atZone(ZoneId.systemDefault())
                        .toLocalDate()
                        .minusDays(1)
                        .atStartOfDay(ZoneId.systemDefault())
                        .toInstant()
        );
        List<String> dateRange = DateUtil.rangeToList(startDate, endDate, DateField.DAY_OF_YEAR)
                .stream()
                .map(dt -> DateUtil.format(dt, DatePattern.PURE_DATE_PATTERN))
                .collect(Collectors.toList());
        List<String> filterFiles = new ArrayList<>();
        if (ECMWF_AIFS.getCode().equals(modelType)) {
            dateRange.forEach(d -> {
                StringBuilder dir = new StringBuilder();
                dir.append(MeteorologyConfig.getEcmwfPath()).append(FORECASTS).append(SPLIT).append(d)
                        .append(SPLIT).append(CYCLE_18).append(Z).append(SPLIT)
                        .append(AIFS_SINGLE).append(SPLIT).append(_0p25).append(SPLIT).append(OPER).append(SPLIT);
                String dateTime = d + CYCLE_18 + MMSS_ZERO;
                for (int h = 0; h <= 24; h += 6) {
                    String base = dir.toString();
                    String fileName = String.format(ECMWF_ATMOS_HTTPS_FILE_TEMPLATE, dateTime, h);
                    String filePath = base + fileName;
                    if (!new File(filePath).exists()) {
                        continue;
                    }
                    filterFiles.add(filePath);
                }
            });
        }
        dateRange.forEach(d -> {
            StringBuilder base = new StringBuilder();
            base.append(MeteorologyConfig.getNcepPath());
            base.append(String.format(GFS_CATALOG_TEMPLATE, d)).append(SPLIT).append(CYCLE_18).append(SPLIT);
            for (int i = 0; i < 24; i += 6) {
                StringBuilder basePath = new StringBuilder(base);
                String hStr = String.format("%03d", i);
                String fileName = null;
                if (NCEP_WAVE.getCode().equals(modelType)) {
                    basePath.append(WAVE).append(SPLIT).append(GRIDDED).append(SPLIT);
                    fileName = String.format(NCEP_WAVE_HTTPS_FILE_TEMPLATE, CYCLE_18, hStr);
                }
                if (NCEP_GFS.getCode().equals(modelType)) {
                    basePath.append(ATMOS).append(SPLIT);
                    fileName = String.format(NCEP_ATMOS_HTTPS_FILE_TEMPLATE, CYCLE_18, hStr);
                }
                if (fileName == null) {
                    continue;
                }
                String filePath = basePath + fileName;
                if (!new File(filePath).exists()) {
                    continue;
                }
                filterFiles.add(filePath);
            }
        });
        return filterFiles;
    }

}
