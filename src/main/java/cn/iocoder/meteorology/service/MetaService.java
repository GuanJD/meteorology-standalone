package cn.iocoder.meteorology.service;

import cn.iocoder.meteorology.analysis.enums.ConditionEnum;
import cn.iocoder.meteorology.analysis.enums.NCEPVarEnum;
import cn.iocoder.meteorology.download.constant.DownloadConstants;
import cn.iocoder.meteorology.download.enums.DownloadMethod;
import cn.iocoder.meteorology.download.enums.NcepAtmosParameter;
import cn.iocoder.meteorology.download.enums.NcepWaveParameter;
import cn.iocoder.meteorology.download.enums.StrategyModelType;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 元数据服务：为前端提供枚举、变量、等级等下拉数据。
 */
@Service
public class MetaService {

    public List<Map<String, Object>> modelTypes() {
        List<Map<String, Object>> result = new ArrayList<>();
        for (StrategyModelType type : StrategyModelType.values()) {
            if (type == StrategyModelType.NCEP || type == StrategyModelType.ECMWF) {
                continue;
            }
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("code", type.getCode());
            item.put("zhName", type.getZhName());
            item.put("showName", type.getShowName());
            result.add(item);
        }
        return result;
    }

    public List<Map<String, Object>> conditions() {
        List<Map<String, Object>> result = new ArrayList<>();
        for (ConditionEnum condition : new ConditionEnum[]{
                ConditionEnum.contains, ConditionEnum.notContains, ConditionEnum.equals,
                ConditionEnum.notEquals, ConditionEnum.greaterThan, ConditionEnum.greaterThanOrEqual,
                ConditionEnum.lessThan, ConditionEnum.lessThanOrEqual}) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("code", condition.getCode());
            item.put("name", condition.getName());
            result.add(item);
        }
        return result;
    }

    /**
     * 气象变量列表。modelType 为 NCEP_WAVE/ECMWF 时返回海浪变量，否则返回大气变量。
     */
    public List<Map<String, Object>> variables(String modelType) {
        boolean wave = StrategyModelType.NCEP_WAVE.getCode().equalsIgnoreCase(modelType);
        return Arrays.stream(NCEPVarEnum.values())
                .filter(v -> wave ? v.name().startsWith("NCEP_WAVE_") : v.name().startsWith("NCEP_ATMOS_"))
                .map(v -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("name", v.getName());
                    item.put("code", v.getCode());
                    item.put("cnDescription", v.getCnDescription());
                    item.put("enDescription", v.getEnDescription());
                    item.put("unit", v.getUnit());
                    return item;
                })
                .collect(Collectors.toList());
    }

    public Map<String, Object> downloadMethods() {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("methods", Arrays.stream(DownloadMethod.values()).map(Enum::name).collect(Collectors.toList()));
        result.put("dataTypes", List.of("system", "custom"));
        result.put("ncepLevels", DownloadConstants.NCEP_GFS_LEVEL_LIST);
        result.put("waveLevels", DownloadConstants.NCEP_WAVE_LEVEL_LIST);
        result.put("atmosParameters", Arrays.stream(NcepAtmosParameter.values()).map(p -> {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("code", p.getCode());
            item.put("enDescription", p.getEnDescription());
            item.put("cnDescription", p.getCnDescription());
            return item;
        }).collect(Collectors.toList()));
        result.put("waveParameters", Arrays.stream(NcepWaveParameter.values()).map(p -> p.getCode())
                .collect(Collectors.toList()));
        return result;
    }

    public Map<String, Object> cronOptions() {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("jobTypes", List.of(
                Map.of("code", 0, "name", "循环任务"),
                Map.of("code", 1, "name", "单次任务"),
                Map.of("code", 2, "name", "Cron 表达式")));
        result.put("execFrequencies", List.of(
                Map.of("code", 0, "name", "每日"),
                Map.of("code", 1, "name", "每周"),
                Map.of("code", 2, "name", "每月")));
        result.put("ruleTypes", List.of(
                Map.of("code", 0, "name", "指定时间"),
                Map.of("code", 1, "name", "重复执行")));
        result.put("ruleUnits", List.of("分钟", "小时"));
        return result;
    }

}
