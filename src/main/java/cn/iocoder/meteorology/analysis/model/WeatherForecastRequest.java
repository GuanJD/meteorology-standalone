package cn.iocoder.meteorology.analysis.model;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 气象预测请求（从 WeatherForecastDTO 抽取，去掉 Web 校验 / Swagger / Spring 注解）。
 */
@Data
public class WeatherForecastRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 气象日期 */
    private Date date;

    /** 数据源：GFS，GFS-WAVE，ECMWF */
    private String dataSource;

    /** 模型类型：atmos/大气，wave/海洋 */
    private String modelType;

    /** 过场动画 */
    private String animate;

    /** 高度（Pa） */
    private Integer height;

    /** 图层 */
    private String overlay;

    /** 变量 */
    private String var;

    /** 纬度 */
    private Double latitude;

    /** 经度 */
    private Double longitude;

    private String startLon;

    private String endLon;

    private String startLat;

    private String endLat;

    private String scaleX;

    private String scaleY;

    /** 唯一 code */
    private String code;

}
