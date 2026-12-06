package cn.iocoder.meteorology.analysis.util;

import cn.hutool.core.util.StrUtil;
import lombok.extern.slf4j.Slf4j;
import ucar.ma2.Array;
import ucar.ma2.Index;
import ucar.nc2.NetcdfFile;
import ucar.nc2.Variable;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * NetCDF 气象数据解析器（从原 WeatherDataParser 抽取）。
 */
@Slf4j
public class WeatherDataParser implements AutoCloseable {

    private final NetcdfFile netcdfFile;

    public WeatherDataParser(String filePath) throws IOException {
        this.netcdfFile = NetcdfFile.open(filePath);
    }

    /**
     * 获取指定气压层的气象数据，支持多个高度层。
     */
    public Map<String, Map<String, List<Float>>> getHeightResolvedWeatherData(String latVarName, String lonVarName,
                                                                              String[] weatherVarNames,
                                                                              int[] pressureLevels) throws IOException {
        Map<String, Map<String, List<Float>>> heightResolvedData = new HashMap<>();
        Variable latitudeVar = netcdfFile.findVariable(latVarName);
        Variable longitudeVar = netcdfFile.findVariable(lonVarName);
        if (latitudeVar == null || longitudeVar == null) {
            throw new IllegalArgumentException("Latitude or longitude variable not found in the file.");
        }
        Array latitudeArray = latitudeVar.read();
        Array longitudeArray = longitudeVar.read();
        int latSize = (int) latitudeArray.getSize();
        int lonSize = (int) longitudeArray.getSize();

        for (String weatherVarName : weatherVarNames) {
            Variable weatherVar = netcdfFile.findVariable(weatherVarName);
            if (weatherVar == null) {
                log.warn("Variable {} not found in the file.", weatherVarName);
                continue;
            }
            Array weatherArray = weatherVar.read();
            int[] shape = weatherArray.getShape();
            Index weatherIndex = weatherArray.getIndex();
            boolean hasPressureDim = shape.length >= 4;

            for (int latIndex = 0; latIndex < latSize; latIndex++) {
                for (int lonIndex = 0; lonIndex < lonSize; lonIndex++) {
                    float latitude = latitudeArray.getFloat(latIndex);
                    float longitude = longitudeArray.getFloat(lonIndex);
                    String key = String.format("%f,%f", latitude, longitude);
                    Map<String, List<Float>> varDataMap = heightResolvedData.computeIfAbsent(key, k -> new HashMap<>());
                    List<Float> heightValues = varDataMap.computeIfAbsent(weatherVarName,
                            k -> new ArrayList<>(Collections.nCopies(pressureLevels.length, 0.0f)));
                    for (int pIndex = 0; pIndex < pressureLevels.length; pIndex++) {
                        float value = hasPressureDim
                                ? weatherArray.getFloat(weatherIndex.set(0, pIndex, latIndex, lonIndex))
                                : weatherArray.getFloat(weatherIndex.set(0, latIndex, lonIndex));
                        heightValues.set(pIndex, value);
                    }
                }
            }
        }
        return heightResolvedData;
    }

    /**
     * 获取指定经纬度点的不同气压高度层的气象数据。
     */
    public Map<String, Float> getWeatherDataByLatLon(String latVarName, String lonVarName,
                                                     String[] weatherVarNames, int levelIndex,
                                                     double targetLat, double targetLon) throws IOException {
        Map<String, Float> pointData = new HashMap<>();
        Variable latitudeVar = netcdfFile.findVariable(latVarName);
        Variable longitudeVar = netcdfFile.findVariable(lonVarName);
        if (latitudeVar == null || longitudeVar == null) {
            throw new IllegalArgumentException("Latitude or longitude variable not found in the file.");
        }
        Array latitudeArray = latitudeVar.read();
        Array longitudeArray = longitudeVar.read();
        int latIndex = findClosestIndex(latitudeArray, targetLat);
        int lonIndex = findClosestIndex(longitudeArray, targetLon);
        if (latIndex == -1 || lonIndex == -1) {
            throw new IllegalArgumentException("Could not find valid latitude/longitude index");
        }
        for (String weatherVarName : weatherVarNames) {
            Variable weatherVar = netcdfFile.findVariable(weatherVarName);
            if (weatherVar == null) {
                log.warn("Variable {} not found in the file.", weatherVarName);
                continue;
            }
            Array weatherArray = weatherVar.read();
            int[] shape = weatherArray.getShape();
            Index weatherIndex = weatherArray.getIndex();
            boolean hasPressureDim = shape.length >= 4;
            float value = 0;
            if (hasPressureDim) {
                if (Objects.nonNull(levelIndex) && StrUtil.containsIgnoreCase(weatherVarName, "_isobaric")) {
                    // 修复原实现中纬度索引重复使用的问题
                    value = weatherArray.getFloat(weatherIndex.set(0, levelIndex, latIndex, lonIndex));
                }
            } else {
                value = weatherArray.getFloat(weatherIndex.set(0, latIndex, lonIndex));
            }
            pointData.put(weatherVarName, value);
        }
        return pointData;
    }

    private int findClosestIndex(Array array, double target) {
        int closestIndex = -1;
        double minDiff = Double.MAX_VALUE;
        for (int i = 0; i < array.getSize(); i++) {
            double diff = Math.abs(array.getDouble(i) - target);
            if (diff < minDiff) {
                minDiff = diff;
                closestIndex = i;
            }
        }
        return closestIndex;
    }

    /**
     * 获取所有经纬度对应的气象数据，针对多个气象变量。
     */
    public Map<String, Map<String, Float>> getAllWeatherData(String latVarName, String lonVarName,
                                                             String[] weatherVarNames) throws IOException {
        Map<String, Map<String, Float>> allWeatherDataMap = new HashMap<>();
        Variable latitudeVar = netcdfFile.findVariable(latVarName);
        Variable longitudeVar = netcdfFile.findVariable(lonVarName);
        if (latitudeVar == null || longitudeVar == null) {
            throw new IllegalArgumentException("Latitude or longitude variable not found in the file.");
        }
        Array latitudeArray = latitudeVar.read();
        Array longitudeArray = longitudeVar.read();
        for (String weatherVarName : weatherVarNames) {
            Variable weatherVar = netcdfFile.findVariable(weatherVarName);
            if (weatherVar == null) {
                log.warn("Variable {} not found in the file.", weatherVarName);
                continue;
            }
            Array weatherArray = weatherVar.read();
            int[] shape = weatherArray.getShape();
            Index weatherIndex = weatherArray.getIndex();
            for (int latIndex = 0; latIndex < latitudeArray.getSize(); latIndex++) {
                for (int lonIndex = 0; lonIndex < longitudeArray.getSize(); lonIndex++) {
                    float latitude = latitudeArray.getFloat(latIndex);
                    float longitude = longitudeArray.getFloat(lonIndex);
                    float weatherData = 0;
                    if (shape.length == 4) {
                        weatherData = weatherArray.getFloat(weatherIndex.set(0, 0, latIndex, lonIndex));
                    } else if (shape.length == 3) {
                        weatherData = weatherArray.getFloat(weatherIndex.set(0, latIndex, lonIndex));
                    }
                    String key = String.format("%f,%f", latitude, longitude);
                    allWeatherDataMap.computeIfAbsent(key, k -> new HashMap<>())
                            .put(weatherVarName, weatherData);
                }
            }
        }
        return allWeatherDataMap;
    }

    /**
     * 根据指定经纬度获取气象数据，针对多个气象变量。
     */
    public Map<String, Float> getWeatherDataByCoordinates(String latVarName, String lonVarName,
                                                          String[] weatherVarNames, float latitude,
                                                          float longitude) throws IOException {
        Map<String, Float> weatherDataMap = new HashMap<>();
        Variable latitudeVar = netcdfFile.findVariable(latVarName);
        Variable longitudeVar = netcdfFile.findVariable(lonVarName);
        if (latitudeVar == null || longitudeVar == null) {
            throw new IllegalArgumentException("Latitude or longitude variable not found in the file.");
        }
        Array latitudeArray = latitudeVar.read();
        Array longitudeArray = longitudeVar.read();
        for (String weatherVarName : weatherVarNames) {
            Variable weatherVar = netcdfFile.findVariable(weatherVarName);
            if (weatherVar == null) {
                log.error("Variable {} not found in the file.", weatherVarName);
                continue;
            }
            Array weatherArray = weatherVar.read();
            int[] shape = weatherArray.getShape();
            Index index = Index.factory(shape);
            int latIndex = findNearestIndex(latitudeArray, latitude);
            int lonIndex = findNearestIndex(longitudeArray, longitude);
            if (latIndex >= 0 && latIndex < latitudeArray.getSize()
                    && lonIndex >= 0 && lonIndex < longitudeArray.getSize()) {
                float weatherData = 0;
                if (shape.length == 4) {
                    weatherData = weatherArray.getFloat(index.set(0, 0, latIndex, lonIndex));
                } else if (shape.length == 3) {
                    weatherData = weatherArray.getFloat(index.set(0, latIndex, lonIndex));
                }
                weatherDataMap.put(weatherVarName, weatherData);
            } else {
                throw new IllegalArgumentException("Latitude or longitude index out of bounds");
            }
        }
        return weatherDataMap;
    }

    /**
     * 根据气象属性值筛选经纬度，仅针对指定的气象变量。
     */
    public Map<String, Map<String, Float>> filterByWeatherVarName(String latVarName, String lonVarName,
                                                                 String[] weatherVarNames,
                                                                 String filterWeatherVarName,
                                                                 float min, float max) throws IOException {
        Map<String, Map<String, Float>> filteredDataMap = new HashMap<>();
        Variable latitudeVar = netcdfFile.findVariable(latVarName);
        Variable longitudeVar = netcdfFile.findVariable(lonVarName);
        if (latitudeVar == null || longitudeVar == null) {
            throw new IllegalArgumentException("Latitude or longitude variable not found in the file.");
        }
        Array latitudeArray = latitudeVar.read();
        Array longitudeArray = longitudeVar.read();
        Variable filterWeatherVar = netcdfFile.findVariable(filterWeatherVarName);
        if (filterWeatherVar == null) {
            throw new IllegalArgumentException("Filter weather variable not found in the file.");
        }
        Map<String, Array> weatherArrays = new HashMap<>();
        for (String weatherVarName : weatherVarNames) {
            Variable weatherVar = netcdfFile.findVariable(weatherVarName);
            if (weatherVar != null) {
                weatherArrays.put(weatherVarName, weatherVar.read());
            } else {
                log.error("Variable {} not found in the file.", weatherVarName);
            }
        }
        Array filterWeatherArray = filterWeatherVar.read();
        int[] shape = filterWeatherArray.getShape();
        Index index = Index.factory(shape);
        for (int latIndex = 0; latIndex < latitudeArray.getSize(); latIndex++) {
            for (int lonIndex = 0; lonIndex < longitudeArray.getSize(); lonIndex++) {
                float latitude = latitudeArray.getFloat(latIndex);
                float longitude = longitudeArray.getFloat(lonIndex);
                float filterWeatherData = 0;
                if (shape.length == 4) {
                    filterWeatherData = filterWeatherArray.getFloat(index.set(0, 0, latIndex, lonIndex));
                } else if (shape.length == 3) {
                    filterWeatherData = filterWeatherArray.getFloat(index.set(0, latIndex, lonIndex));
                }
                if (filterWeatherData >= min && filterWeatherData <= max) {
                    String key = String.format("%f,%f", latitude, longitude);
                    Map<String, Float> weatherDataMap = new HashMap<>();
                    for (Map.Entry<String, Array> entry : weatherArrays.entrySet()) {
                        Array weatherArray = entry.getValue();
                        float weatherData = 0;
                        if (shape.length == 4) {
                            weatherData = weatherArray.getFloat(index.set(0, 0, latIndex, lonIndex));
                        } else if (shape.length == 3) {
                            weatherData = weatherArray.getFloat(index.set(0, latIndex, lonIndex));
                        }
                        weatherDataMap.put(entry.getKey(), weatherData);
                    }
                    filteredDataMap.put(key, weatherDataMap);
                }
            }
        }
        return filteredDataMap;
    }

    /**
     * 获取特定经纬度区域内的气象数据，针对多个气象变量。
     */
    public Map<String, Map<String, Float>> getWeatherDataInBoundingBox(String latVarName, String lonVarName,
                                                                       String[] weatherVarNames,
                                                                       float minLat, float maxLat,
                                                                       float minLon, float maxLon) throws IOException {
        Map<String, Map<String, Float>> allWeatherDataMap = new HashMap<>();
        Variable latitudeVar = netcdfFile.findVariable(latVarName);
        Variable longitudeVar = netcdfFile.findVariable(lonVarName);
        if (latitudeVar == null || longitudeVar == null) {
            throw new IllegalArgumentException("Latitude or longitude variable not found in the file.");
        }
        Array latitudeArray = latitudeVar.read();
        Array longitudeArray = longitudeVar.read();
        Map<String, Array> weatherArrays = new HashMap<>();
        for (String weatherVarName : weatherVarNames) {
            Variable weatherVar = netcdfFile.findVariable(weatherVarName);
            if (weatherVar != null) {
                weatherArrays.put(weatherVarName, weatherVar.read());
            } else {
                log.warn("Variable {} not found in the file.", weatherVarName);
            }
        }
        for (int latIndex = 0; latIndex < latitudeArray.getSize(); latIndex++) {
            float latitude = latitudeArray.getFloat(latIndex);
            if (latitude < minLat || latitude > maxLat) {
                continue;
            }
            for (int lonIndex = 0; lonIndex < longitudeArray.getSize(); lonIndex++) {
                float longitude = longitudeArray.getFloat(lonIndex);
                if (longitude < minLon || longitude > maxLon) {
                    continue;
                }
                String key = String.format("%f,%f", latitude, longitude);
                Map<String, Float> weatherDataMap = new HashMap<>();
                for (Map.Entry<String, Array> entry : weatherArrays.entrySet()) {
                    Array weatherArray = entry.getValue();
                    int[] shape = weatherArray.getShape();
                    Index index = Index.factory(shape);
                    float weatherData;
                    if (shape.length == 4) {
                        weatherData = weatherArray.getFloat(index.set(0, 0, latIndex, lonIndex));
                    } else if (shape.length == 3) {
                        weatherData = weatherArray.getFloat(index.set(0, latIndex, lonIndex));
                    } else {
                        continue;
                    }
                    weatherDataMap.put(entry.getKey(), weatherData);
                }
                allWeatherDataMap.put(key, weatherDataMap);
            }
        }
        return allWeatherDataMap;
    }

    private int findNearestIndex(Array array, float value) {
        int nearestIndex = 0;
        float minDiff = Math.abs(array.getFloat(0) - value);
        for (int i = 1; i < array.getSize(); i++) {
            float diff = Math.abs(array.getFloat(i) - value);
            if (diff < minDiff) {
                minDiff = diff;
                nearestIndex = i;
            }
        }
        return nearestIndex;
    }

    @Override
    public void close() throws IOException {
        if (netcdfFile != null) {
            netcdfFile.close();
        }
    }

}
