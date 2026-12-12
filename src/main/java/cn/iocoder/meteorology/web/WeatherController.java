package cn.iocoder.meteorology.web;

import cn.iocoder.meteorology.analysis.model.WeatherForecastRequest;
import cn.iocoder.meteorology.analysis.model.WeatherForecastResult;
import cn.iocoder.meteorology.common.api.ApiResponse;
import cn.iocoder.meteorology.service.WeatherService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 天气预测接口。
 */
@RestController
@RequestMapping("/api/weather")
public class WeatherController {

    private final WeatherService weatherService;

    public WeatherController(WeatherService weatherService) {
        this.weatherService = weatherService;
    }

    /**
     * 未来 5 天、每 3 小时一次的单点天气预测。
     */
    @PostMapping("/forecast")
    public ApiResponse<List<WeatherForecastResult>> forecast(@RequestBody WeatherForecastRequest request) {
        return ApiResponse.ok(weatherService.forecast(request));
    }

    /**
     * 当前时刻单点天气预测。
     */
    @PostMapping("/current")
    public ApiResponse<WeatherForecastResult> current(@RequestBody WeatherForecastRequest request) {
        return ApiResponse.ok(weatherService.current(request));
    }

    /**
     * 构建区域气象数据 THREDDS OPeNDAP 下载地址。
     */
    @PostMapping("/ncfile")
    public ApiResponse<String> ncFile(@RequestBody WeatherForecastRequest request) {
        return ApiResponse.ok(weatherService.ncFile(request));
    }

    /**
     * 数据目录概览。
     */
    @GetMapping("/overview")
    public ApiResponse<Map<String, Object>> overview() {
        return ApiResponse.ok(weatherService.dataOverview());
    }

    @GetMapping("/calc/wind-level")
    public ApiResponse<Integer> windLevel(@RequestParam double speed) {
        return ApiResponse.ok(weatherService.speedToLevel(speed));
    }

    @GetMapping("/calc/wind-direction")
    public ApiResponse<String> windDirection(@RequestParam double u, @RequestParam double v) {
        return ApiResponse.ok(weatherService.windDirection(u, v));
    }

    @GetMapping("/calc/fog-level")
    public ApiResponse<String> fogLevel(@RequestParam float visibility) {
        return ApiResponse.ok(weatherService.fogLevel(visibility));
    }

}
