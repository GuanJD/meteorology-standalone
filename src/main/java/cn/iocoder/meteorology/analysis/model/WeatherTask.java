package cn.iocoder.meteorology.analysis.model;

import lombok.Data;

import java.io.Serializable;

/**
 * 异步天气读取任务（从 SyncQueueWeatherTask 抽取）。
 */
@Data
public class WeatherTask implements Serializable {

    private static final long serialVersionUID = 1L;

    private String url;

    private String date;

    private String fileName;

    private String ncFile;

    private Float startLat;

    private Float endLat;

    private Float startLon;

    private Float endLon;

    private String cacheKey;

    private String[] weatherVars;

}
