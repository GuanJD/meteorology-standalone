package cn.iocoder.meteorology.service;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.meteorology.analysis.model.WeatherForecastRequest;
import cn.iocoder.meteorology.analysis.model.WeatherForecastResult;
import cn.iocoder.meteorology.analysis.service.WeatherForecastService;
import cn.iocoder.meteorology.common.config.MeteorologyConfig;
import cn.iocoder.meteorology.common.exception.BusinessException;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.File;
import java.util.List;
import java.util.Objects;

/**
 * 天气预测服务门面。THREDDS 地址变化时自动重建底层服务实例。
 */
@Service
public class WeatherService {

    private static final Logger log = LoggerFactory.getLogger(WeatherService.class);

    private WeatherForecastService delegate;

    private String currentHost;

    public synchronized WeatherForecastService getDelegate() {
        String host = MeteorologyConfig.getThreddsHost();
        if (delegate == null || !Objects.equals(currentHost, host)) {
            if (delegate != null) {
                delegate.shutdown();
            }
            delegate = new WeatherForecastService(host);
            currentHost = host;
            log.info("初始化天气预测服务, threddsHost={}", host);
        }
        return delegate;
    }

    public List<WeatherForecastResult> forecast(WeatherForecastRequest request) {
        validateDataSource(request);
        return getDelegate().queryWeatherForecast(request);
    }

    public WeatherForecastResult current(WeatherForecastRequest request) {
        validateDataSource(request);
        if (request.getLatitude() == null || request.getLongitude() == null) {
            throw new BusinessException("缺失经纬度坐标参数信息");
        }
        return getDelegate().forecastLocation(request);
    }

    public String ncFile(WeatherForecastRequest request) {
        return getDelegate().forecastNCFile(request);
    }

    public int speedToLevel(double speed) {
        return getDelegate().speedToLevel(speed);
    }

    public String windDirection(double u, double v) {
        return getDelegate().getWindDirection(u, v);
    }

    public String fogLevel(float visibility) {
        return getDelegate().calculateFogLevel(visibility);
    }

    /**
     * 数据目录概览，用于首页展示。
     */
    public java.util.Map<String, Object> dataOverview() {
        java.util.Map<String, Object> overview = new java.util.LinkedHashMap<>();
        overview.put("ncepPath", MeteorologyConfig.getNcepPath());
        overview.put("ecmwfPath", MeteorologyConfig.getEcmwfPath());
        overview.put("ncepExists", new File(MeteorologyConfig.getNcepPath()).exists());
        overview.put("ecmwfExists", new File(MeteorologyConfig.getEcmwfPath()).exists());
        overview.put("threddsHost", MeteorologyConfig.getThreddsHost());
        overview.put("threddsConfigured", StrUtil.isNotBlank(MeteorologyConfig.getThreddsHost()));
        return overview;
    }

    private void validateDataSource(WeatherForecastRequest request) {
        if (request == null) {
            throw new BusinessException("请求参数不能为空");
        }
        if (StrUtil.isBlank(request.getDataSource())) {
            throw new BusinessException("气象模型数据源类型不能为空");
        }
    }

    @PreDestroy
    public synchronized void shutdown() {
        if (delegate != null) {
            delegate.shutdown();
            delegate = null;
        }
    }

}
