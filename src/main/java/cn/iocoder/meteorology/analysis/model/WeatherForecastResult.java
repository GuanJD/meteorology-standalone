package cn.iocoder.meteorology.analysis.model;

import lombok.Data;

import java.io.Serializable;
import java.util.Map;

/**
 * 气象预测结果（从 WeatherForecastRespDTO 抽取）。
 */
@Data
public class WeatherForecastResult implements Serializable {

    private static final long serialVersionUID = 1L;

    private String date;

    private String week;

    private String hour;

    /** 天气 */
    private String weather = "无";

    /** 温度 */
    private String temperature = "无";

    /** 雨 */
    private String rain = "无";

    /** 风 */
    private String wind = "无";

    /** 降雪 */
    private String snow = "无";

    /** 能见度 */
    private String visibility = "无";

    /** 阵风 */
    private String gust = "无";

    /** 风向 */
    private String windDirection = "无";

    /** 湿度 */
    private String humidity = "无";

    /** 海浪 */
    private String wave = "无";

    /** 涌浪 */
    private String swell = "无";

    /** 周期 */
    private String cycle = "无";

    private Map<String, Object> others;

}
