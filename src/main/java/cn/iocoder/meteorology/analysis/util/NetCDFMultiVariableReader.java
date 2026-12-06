package cn.iocoder.meteorology.analysis.util;

import cn.hutool.core.io.FileUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ucar.ma2.Array;
import ucar.ma2.InvalidRangeException;
import ucar.nc2.Dimension;
import ucar.nc2.NetcdfFile;
import ucar.nc2.NetcdfFiles;
import ucar.nc2.Variable;

import java.io.IOException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * NetCDF / GRIB2 多点变量读取器（从原 NetCDFMultiVariableReader 抽取）。
 */
public final class NetCDFMultiVariableReader {

    private static final Logger log = LoggerFactory.getLogger(NetCDFMultiVariableReader.class);

    private static final Map<String, Integer> PRESSURE_INDEX_CACHE = new ConcurrentHashMap<>();

    private static final Map<String, NetcdfFile> FILE_CACHE = new ConcurrentHashMap<>();

    private NetCDFMultiVariableReader() {
    }

    /**
     * 按时间、经度、纬度下标直接读取变量值（不带气压层）。
     */
    public static Map<String, Float> readPointValuesByIndices(String filePath, Set<String> variableNames,
                                                              double targetLon, double targetLat)
            throws IOException, InvalidRangeException {
        Map<String, Float> resultMap = new HashMap<>(variableNames.size());
        if (!FileUtil.exist(filePath)) {
            return resultMap;
        }
        NetcdfFile ncFile = getCachedFile(filePath);
        int[] latLonIdx = getLatLonIndex(ncFile, targetLat, targetLon);
        int latIdx = latLonIdx[0];
        int lonIdx = latLonIdx[1];
        for (String varName : variableNames) {
            Variable var = ncFile.findVariable(varName);
            if (var == null) {
                log.warn("变量 '{}' 不存在", varName);
                continue;
            }
            int[] origin = buildOriginArrayWithoutPressure(var, 0, latIdx, lonIdx);
            resultMap.put(varName, readSinglePoint(var, origin));
        }
        return resultMap;
    }

    /**
     * 读取指定经纬度、指定气压层的多个变量值。
     */
    public static Map<String, Float> readPointValues(String filePath, Set<String> variableNames,
                                                     double targetLon, double targetLat, float targetPressure)
            throws IOException, InvalidRangeException {
        Map<String, Float> resultMap = new HashMap<>(variableNames.size());
        if (!FileUtil.exist(filePath)) {
            return resultMap;
        }
        NetcdfFile ncFile = getCachedFile(filePath);
        int[] latLonIdx = getLatLonIndex(ncFile, targetLat, targetLon);
        int latIdx = latLonIdx[0];
        int lonIdx = latLonIdx[1];
        for (String varName : variableNames) {
            Variable var = ncFile.findVariable(varName);
            if (var == null) {
                log.warn("变量 '{}' 不存在", varName);
                continue;
            }
            boolean usePressure = false;
            List<Dimension> dims = var.getDimensions();
            for (Dimension dim : dims) {
                if (dim.getShortName().equalsIgnoreCase("isobaric")) {
                    usePressure = varName.contains("isobaric");
                    break;
                }
            }
            int presIdx = -1;
            if (usePressure) {
                presIdx = getPressureIndex(ncFile, targetPressure);
            }
            int[] origin = usePressure
                    ? buildOriginArray(var, 0, presIdx, latIdx, lonIdx)
                    : buildOriginArrayWithoutPressure(var, 0, latIdx, lonIdx);
            resultMap.put(varName, readSinglePoint(var, origin));
        }
        return resultMap;
    }

    private static NetcdfFile getCachedFile(String filePath) throws IOException {
        return FILE_CACHE.computeIfAbsent(filePath, path -> {
            try {
                return NetcdfFiles.open(path);
            } catch (IOException e) {
                throw new RuntimeException("无法打开文件: " + path, e);
            }
        });
    }

    private static int getPressureIndex(NetcdfFile ncFile, float targetPressure) throws IOException {
        String cacheKey = ncFile.getLocation() + ":" + targetPressure;
        Integer cached = PRESSURE_INDEX_CACHE.get(cacheKey);
        if (cached != null) {
            return cached;
        }
        Variable presVar = findVariableByCommonNames(ncFile, "isobaric");
        if (presVar == null) {
            throw new IllegalStateException("找不到气压变量");
        }
        Array presData = presVar.read();
        int index = -1;
        float minDiff = Float.MAX_VALUE;
        for (int i = 0; i < presData.getSize(); i++) {
            float p = presData.getFloat(i);
            float diff = Math.abs(p - targetPressure);
            if (diff < minDiff) {
                minDiff = diff;
                index = i;
            }
        }
        if (index == -1 || minDiff > 1000.0f) {
            throw new IllegalStateException("未找到接近" + targetPressure + "hPa的气压层");
        }
        PRESSURE_INDEX_CACHE.put(cacheKey, index);
        return index;
    }

    private static Variable findVariableByCommonNames(NetcdfFile ncFile, String... names) {
        for (String name : names) {
            Variable var = ncFile.findVariable(name);
            if (var != null) {
                return var;
            }
        }
        return null;
    }

    private static int[] getLatLonIndex(NetcdfFile ncFile, double targetLat, double targetLon) throws IOException {
        Variable latVar = findVariableByCommonNames(ncFile, "lat", "latitude");
        if (latVar == null) {
            throw new IllegalStateException("找不到纬度变量");
        }
        Array latData = latVar.read();
        Variable lonVar = findVariableByCommonNames(ncFile, "lon", "longitude");
        if (lonVar == null) {
            throw new IllegalStateException("找不到经度变量");
        }
        Array lonData = lonVar.read();
        int latIdx = findClosestIndex(latData, (float) targetLat);
        int lonIdx = findWrappedLonIndex(lonData, (float) targetLon);
        return new int[]{latIdx, lonIdx};
    }

    private static int findClosestIndex(Array data, float target) {
        float minDiff = Float.MAX_VALUE;
        int index = 0;
        for (int i = 0; i < data.getSize(); i++) {
            float diff = Math.abs(data.getFloat(i) - target);
            if (diff < minDiff) {
                minDiff = diff;
                index = i;
            }
        }
        return index;
    }

    private static int findWrappedLonIndex(Array lonData, float targetLon) {
        float normalizedLon = normalizeLon(targetLon);
        float minDiff = Float.MAX_VALUE;
        int index = 0;
        for (int i = 0; i < lonData.getSize(); i++) {
            float normalizedDataLon = normalizeLon(lonData.getFloat(i));
            float diff = Math.min(Math.abs(normalizedDataLon - normalizedLon),
                    360 - Math.abs(normalizedDataLon - normalizedLon));
            if (diff < minDiff) {
                minDiff = diff;
                index = i;
            }
        }
        return index;
    }

    private static float normalizeLon(float lon) {
        float normalized = lon % 360;
        if (normalized < 0) {
            normalized += 360;
        }
        return normalized;
    }

    private static int[] buildOriginArray(Variable var, int timeIdx, int presIdx, int latIdx, int lonIdx) {
        List<Dimension> dims = var.getDimensions();
        int[] origin = new int[dims.size()];
        Arrays.fill(origin, 0);
        for (int i = 0; i < dims.size(); i++) {
            String dimName = dims.get(i).getShortName().toLowerCase();
            if (dimName.equalsIgnoreCase("time") || dimName.equalsIgnoreCase("time1")) {
                origin[i] = timeIdx;
            } else if (dimName.equalsIgnoreCase("isobaric")) {
                origin[i] = presIdx;
            } else if (dimName.equalsIgnoreCase("lat") || dimName.equalsIgnoreCase("latitude")) {
                origin[i] = latIdx;
            } else if (dimName.equalsIgnoreCase("lon") || dimName.equalsIgnoreCase("longitude")) {
                origin[i] = lonIdx;
            }
        }
        return origin;
    }

    private static int[] buildOriginArrayWithoutPressure(Variable var, int timeIdx, int latIdx, int lonIdx) {
        List<Dimension> dims = var.getDimensions();
        int[] origin = new int[dims.size()];
        Arrays.fill(origin, 0);
        for (int i = 0; i < dims.size(); i++) {
            String dimName = dims.get(i).getShortName().toLowerCase();
            if (dimName.equalsIgnoreCase("time") || dimName.equalsIgnoreCase("time1")) {
                origin[i] = timeIdx;
            } else if (dimName.equalsIgnoreCase("lat") || dimName.equalsIgnoreCase("latitude")) {
                origin[i] = latIdx;
            } else if (dimName.equalsIgnoreCase("lon") || dimName.equalsIgnoreCase("longitude")) {
                origin[i] = lonIdx;
            }
        }
        return origin;
    }

    private static float readSinglePoint(Variable var, int[] origin) throws IOException, InvalidRangeException {
        int rank = var.getRank();
        int[] count = new int[rank];
        Arrays.fill(count, 1);
        Array data = var.read(origin, count);
        return data.getFloat(0);
    }

    /**
     * 关闭所有缓存的文件句柄。
     */
    public static void closeAllCachedFiles() {
        for (NetcdfFile ncFile : FILE_CACHE.values()) {
            try {
                ncFile.close();
            } catch (IOException e) {
                log.warn("关闭文件失败: {}", e.getMessage());
            }
        }
        FILE_CACHE.clear();
        PRESSURE_INDEX_CACHE.clear();
        log.info("关闭所有缓存的文件资源完成");
    }

}
