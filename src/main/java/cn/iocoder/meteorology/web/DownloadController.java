package cn.iocoder.meteorology.web;

import cn.iocoder.meteorology.common.api.ApiResponse;
import cn.iocoder.meteorology.common.api.PageResult;
import cn.iocoder.meteorology.common.exception.BusinessException;
import cn.iocoder.meteorology.download.model.DownloadConfig;
import cn.iocoder.meteorology.download.model.DownloadStrategy;
import cn.iocoder.meteorology.persistence.entity.DownloadRecordEntity;
import cn.iocoder.meteorology.service.DownloadExecutionService;
import cn.iocoder.meteorology.service.DownloadStrategyService;
import cn.iocoder.meteorology.web.dto.CronPreviewRequest;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * 气象数据下载策略接口。
 */
@RestController
@RequestMapping("/api/download")
public class DownloadController {

    private final DownloadStrategyService strategyService;

    public DownloadController(DownloadStrategyService strategyService) {
        this.strategyService = strategyService;
    }

    @GetMapping("/strategies")
    public ApiResponse<PageResult<DownloadStrategy>> page(@RequestParam(required = false) String keyword,
                                                          @RequestParam(required = false) String status,
                                                          @RequestParam(defaultValue = "1") int page,
                                                          @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.ok(strategyService.page(keyword, status, page, size));
    }

    @GetMapping("/strategies/{id}")
    public ApiResponse<DownloadStrategy> get(@PathVariable Long id) {
        return ApiResponse.ok(strategyService.get(id));
    }

    @PostMapping("/strategies")
    public ApiResponse<DownloadStrategy> create(@RequestBody DownloadStrategy request) {
        return ApiResponse.ok(strategyService.create(request));
    }

    @PutMapping("/strategies/{id}")
    public ApiResponse<DownloadStrategy> update(@PathVariable Long id, @RequestBody DownloadStrategy request) {
        return ApiResponse.ok(strategyService.update(id, request));
    }

    @DeleteMapping("/strategies/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        strategyService.delete(id);
        return ApiResponse.ok();
    }

    @PutMapping("/strategies/{id}/status")
    public ApiResponse<DownloadStrategy> toggle(@PathVariable Long id, @RequestParam boolean enabled) {
        return ApiResponse.ok(strategyService.toggle(id, enabled));
    }

    /**
     * 测试下载地址连通性（404 表示模型数据尚未发布）。
     */
    @PostMapping("/strategies/{id}/test-connect")
    public ApiResponse<Boolean> testConnect(@PathVariable Long id) {
        return ApiResponse.ok(strategyService.testConnect(id));
    }

    /**
     * 立即执行一次下载，返回执行记录 ID。
     */
    @PostMapping("/strategies/{id}/execute")
    public ApiResponse<Long> execute(@PathVariable Long id) {
        return ApiResponse.ok(strategyService.execute(id));
    }

    @GetMapping("/records")
    public ApiResponse<PageResult<DownloadRecordEntity>> records(@RequestParam(required = false) Long strategyId,
                                                                 @RequestParam(defaultValue = "1") int page,
                                                                 @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.ok(strategyService.records(strategyId, page, size));
    }

    @GetMapping("/records/{id}")
    public ApiResponse<DownloadRecordEntity> record(@PathVariable Long id) {
        return ApiResponse.ok(strategyService.getRecord(id));
    }

    /**
     * 查询下载实时进度。
     */
    @GetMapping("/records/{id}/progress")
    public ApiResponse<DownloadExecutionService.Progress> progress(@PathVariable Long id) {
        return ApiResponse.ok(strategyService.progress(id));
    }

    /**
     * 查询 NCEP GRIB 过滤参数。
     *
     * @param type gfs / wave
     */
    @GetMapping("/params")
    public ApiResponse<List<String>> params(@RequestParam(defaultValue = "gfs") String type) {
        return ApiResponse.ok(strategyService.queryNcepFilterParams(type));
    }

    /**
     * 上传参数模板 Excel，解析为下载配置。
     */
    @PostMapping("/import-parameters")
    public ApiResponse<DownloadConfig> importParameters(@RequestPart("file") MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("请选择参数模板 Excel 文件");
        }
        return ApiResponse.ok(strategyService.importParameters(file.getInputStream()));
    }

    /**
     * Cron 预览：可传表达式或可视化配置。
     */
    @PostMapping("/cron/preview")
    public ApiResponse<Map<String, Object>> cronPreview(@RequestBody CronPreviewRequest request) {
        return ApiResponse.ok(strategyService.cronPreview(request.getExpression(), request.getCronInfo()));
    }

    @GetMapping("/cron/validate")
    public ApiResponse<Map<String, Object>> cronValidate(@RequestParam String expression) {
        return ApiResponse.ok(strategyService.cronPreview(expression, null));
    }

}
