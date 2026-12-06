package cn.iocoder.meteorology.download.util;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.poi.excel.ExcelReader;
import cn.hutool.poi.excel.ExcelUtil;
import cn.iocoder.meteorology.download.constant.DownloadConstants;
import cn.iocoder.meteorology.download.enums.NcepSubregionParam;
import cn.iocoder.meteorology.download.model.DownloadConfig;
import cn.iocoder.meteorology.download.model.excel.Level;
import cn.iocoder.meteorology.download.model.excel.Parameter;
import cn.iocoder.meteorology.download.model.excel.Region;

import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * NCEP 下载参数模板 Excel 解析器（从 DownloadStrategyServiceImpl#importParameters 抽取）。
 */
public final class ParameterExcelParser {

    private ParameterExcelParser() {
    }

    /**
     * 解析参数模板，生成带 filterUrl 的下载配置。
     *
     * @param inputStream 参数模板 Excel 输入流
     * @return 下载配置；若模板中没有有效参数则返回 null
     */
    public static DownloadConfig parse(InputStream inputStream) {
        if (inputStream == null) {
            throw new IllegalArgumentException("参数模板为空");
        }
        ExcelReader reader = ExcelUtil.getReader(inputStream);
        List<Parameter> parameters = reader.setSheet(DownloadConstants.PARAMETERS)
                .setIgnoreEmptyRow(true).read(1, 2, Parameter.class);
        List<Level> levels = reader.setSheet(DownloadConstants.LEVELS)
                .setIgnoreEmptyRow(true).read(1, 2, Level.class);
        List<Region> regions = reader.setSheet(DownloadConstants.REGIONS)
                .setIgnoreEmptyRow(true).read(1, 2, Region.class);

        DownloadConfig result = new DownloadConfig();

        String varStr = null;
        if (CollectionUtil.isNotEmpty(parameters)) {
            List<String> vars = parameters.stream()
                    .map(Parameter::getName)
                    .filter(StrUtil::isNotBlank)
                    .collect(Collectors.toList());
            result.setVariables(vars);
            varStr = DownloadUrlBuilder.buildParamString(vars);
        }

        String levelStr = null;
        if (CollectionUtil.isNotEmpty(levels)) {
            List<String> levs = levels.stream()
                    .map(Level::getName)
                    .filter(StrUtil::isNotBlank)
                    .collect(Collectors.toList());
            result.setLevels(levs);
            levelStr = DownloadUrlBuilder.buildLevString(levs);
        }

        String regiStr = null;
        if (CollectionUtil.isNotEmpty(regions)) {
            Map<String, String> subregion = new HashMap<>();
            StringBuilder regionStr = new StringBuilder("&");
            regions.stream()
                    .filter(region -> StrUtil.isNotBlank(region.getName()))
                    .forEach(region -> {
                        for (NcepSubregionParam value : NcepSubregionParam.values()) {
                            if (value.getZhName().equals(region.getName())
                                    && StrUtil.isNotBlank(region.getParameterValue())) {
                                regionStr.append(value.getEnName()).append("=")
                                        .append(region.getParameterValue());
                                subregion.put(value.getEnName(), region.getParameterValue());
                            }
                        }
                    });
            regiStr = regionStr.toString();
            result.setSubregion(subregion);
        }

        String filterUrl = "";
        if (StrUtil.isNotBlank(varStr)) {
            filterUrl += varStr;
        }
        if (StrUtil.isNotBlank(levelStr)) {
            filterUrl += levelStr;
        }
        if (StrUtil.isNotBlank(regiStr)) {
            filterUrl += regiStr;
        }
        if (StrUtil.isBlank(filterUrl)) {
            return null;
        }
        result.setFilterUrl(filterUrl);
        return result;
    }

}
