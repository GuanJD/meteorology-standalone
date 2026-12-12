package cn.iocoder.meteorology.web;

import cn.iocoder.meteorology.common.api.ApiResponse;
import cn.iocoder.meteorology.service.MetaService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 元数据接口：模型、变量、条件、Cron 选项等。
 */
@RestController
@RequestMapping("/api/meta")
public class MetaController {

    private final MetaService metaService;

    public MetaController(MetaService metaService) {
        this.metaService = metaService;
    }

    @GetMapping("/models")
    public ApiResponse<List<Map<String, Object>>> models() {
        return ApiResponse.ok(metaService.modelTypes());
    }

    @GetMapping("/conditions")
    public ApiResponse<List<Map<String, Object>>> conditions() {
        return ApiResponse.ok(metaService.conditions());
    }

    @GetMapping("/variables")
    public ApiResponse<List<Map<String, Object>>> variables(@RequestParam(defaultValue = "NCEP_GFS") String modelType) {
        return ApiResponse.ok(metaService.variables(modelType));
    }

    @GetMapping("/download")
    public ApiResponse<Map<String, Object>> download() {
        return ApiResponse.ok(metaService.downloadMethods());
    }

    @GetMapping("/cron")
    public ApiResponse<Map<String, Object>> cron() {
        return ApiResponse.ok(metaService.cronOptions());
    }

}
