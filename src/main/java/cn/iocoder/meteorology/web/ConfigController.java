package cn.iocoder.meteorology.web;

import cn.iocoder.meteorology.common.api.ApiResponse;
import cn.iocoder.meteorology.service.ConfigService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 系统配置接口。
 */
@RestController
@RequestMapping("/api/config")
public class ConfigController {

    private final ConfigService configService;

    public ConfigController(ConfigService configService) {
        this.configService = configService;
    }

    @GetMapping
    public ApiResponse<Map<String, Object>> get() {
        return ApiResponse.ok(configService.view());
    }

    @PutMapping
    public ApiResponse<Map<String, Object>> update(@RequestBody Map<String, String> values) {
        return ApiResponse.ok(configService.update(values));
    }

}
