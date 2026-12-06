package cn.iocoder.meteorology.analysis.util;

import ucar.nc2.NetcdfFile;
import ucar.nc2.Variable;
import ucar.nc2.dataset.NetcdfDataset;

import java.io.IOException;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * GRIB2 变量名与缩写提取器（从原 Grib2VariableExtractor 抽取）。
 */
public final class Grib2VariableExtractor {

    private static final List<String> POSSIBLE_VARIABLE_NAME_ATTRIBUTES = Arrays.asList(
            "name", "long_name", "standard_name", "GRIB_name");

    private static final List<String> POSSIBLE_ABBREVIATION_ATTRIBUTES = Arrays.asList(
            "abbreviation", "GRIB_abbreviation", "short_name");

    private Grib2VariableExtractor() {
    }

    /**
     * 从 GRIB2 文件中提取变量名和缩写的映射。
     */
    public static Map<String, String> extractVariableAbbreviations(String filePath) {
        Map<String, String> resultMap = new LinkedHashMap<>();
        try (NetcdfFile ncFile = NetcdfDataset.openFile(filePath, null)) {
            List<Variable> variables = ncFile.getVariables();
            for (Variable variable : variables) {
                String variableName = variable.getShortName();
                String abbreviation = getAbbreviation(variable);
                if (variableName != null && !variableName.isEmpty() && abbreviation != null) {
                    resultMap.put(variableName, abbreviation);
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading GRIB2 file: " + e.getMessage());
        }
        return resultMap;
    }

    private static String getAbbreviation(Variable variable) {
        for (String attrName : POSSIBLE_ABBREVIATION_ATTRIBUTES) {
            String attrValue = variable.findAttributeString(attrName, null);
            if (attrValue != null && !attrValue.isEmpty()) {
                return attrValue;
            }
        }
        String name = variable.getShortName();
        if (name != null && name.contains("_")) {
            String[] parts = name.split("_");
            StringBuilder sb = new StringBuilder();
            for (String part : parts) {
                if (!part.isEmpty()) {
                    sb.append(part.charAt(0));
                }
            }
            if (sb.length() > 0) {
                return sb.toString().toUpperCase();
            }
        }
        return null;
    }

}
