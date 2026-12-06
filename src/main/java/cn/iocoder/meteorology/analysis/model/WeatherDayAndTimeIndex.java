package cn.iocoder.meteorology.analysis.model;

import cn.hutool.core.date.DateTime;
import lombok.Data;

import java.io.Serializable;

/**
 * 气象日期与时间索引。
 */
@Data
public class WeatherDayAndTimeIndex implements Serializable {

    private static final long serialVersionUID = 1L;

    private String indexDate;

    private String indexTime;

    private DateTime indexDay;

}
