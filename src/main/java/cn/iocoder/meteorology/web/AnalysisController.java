package cn.iocoder.meteorology.web;

import cn.iocoder.meteorology.analysis.model.AnalysisStrategy;
import cn.iocoder.meteorology.common.api.ApiResponse;
import cn.iocoder.meteorology.common.api.PageResult;
import cn.iocoder.meteorology.common.exception.BusinessException;
import cn.iocoder.meteorology.persistence.entity.AnalysisRecordEntity;
import cn.iocoder.meteorology.service.AnalysisStrategyService;
import cn.iocoder.meteorology.service.FileStorageService;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.nio.file.Paths;

/**
 * 气象分析策略接口。
 */
@RestController
@RequestMapping("/api/analysis")
public class AnalysisController {

    private final AnalysisStrategyService strategyService;

    private final FileStorageService fileStorageService;

    public AnalysisController(AnalysisStrategyService strategyService, FileStorageService fileStorageService) {
        this.strategyService = strategyService;
        this.fileStorageService = fileStorageService;
    }

    @GetMapping("/strategies")
    public ApiResponse<PageResult<AnalysisStrategy>> page(@RequestParam(required = false) String keyword,
                                                          @RequestParam(required = false) String status,
                                                          @RequestParam(defaultValue = "1") int page,
                                                          @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.ok(strategyService.page(keyword, status, page, size));
    }

    @GetMapping("/strategies/{id}")
    public ApiResponse<AnalysisStrategy> get(@PathVariable Long id) {
        return ApiResponse.ok(strategyService.get(id));
    }

    @PostMapping("/strategies")
    public ApiResponse<AnalysisStrategy> create(@RequestBody AnalysisStrategy request) {
        return ApiResponse.ok(strategyService.create(request));
    }

    @PutMapping("/strategies/{id}")
    public ApiResponse<AnalysisStrategy> update(@PathVariable Long id, @RequestBody AnalysisStrategy request) {
        return ApiResponse.ok(strategyService.update(id, request));
    }

    @DeleteMapping("/strategies/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        strategyService.delete(id);
        return ApiResponse.ok();
    }

    @PutMapping("/strategies/{id}/status")
    public ApiResponse<AnalysisStrategy> toggle(@PathVariable Long id, @RequestParam boolean enabled) {
        return ApiResponse.ok(strategyService.toggle(id, enabled));
    }

    /**
     * 立即执行一次分析，返回执行记录 ID。
     */
    @PostMapping("/strategies/{id}/execute")
    public ApiResponse<Long> execute(@PathVariable Long id) {
        return ApiResponse.ok(strategyService.execute(id));
    }

    @GetMapping("/records")
    public ApiResponse<PageResult<AnalysisRecordEntity>> records(@RequestParam(required = false) Long strategyId,
                                                                 @RequestParam(defaultValue = "1") int page,
                                                                 @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.ok(strategyService.records(strategyId, page, size));
    }

    @GetMapping("/records/{id}")
    public ApiResponse<AnalysisRecordEntity> record(@PathVariable Long id) {
        return ApiResponse.ok(strategyService.getRecord(id));
    }

    /**
     * 下载分析报告 Excel。
     */
    @GetMapping("/records/{id}/download")
    public ResponseEntity<Resource> download(@PathVariable Long id) {
        AnalysisRecordEntity record = strategyService.getRecord(id);
        if (record.getExcelPath() == null || record.getExcelPath().isBlank()) {
            throw new BusinessException("该记录没有生成分析报告");
        }
        Resource resource = fileStorageService.load(record.getExcelPath());
        String fileName = Paths.get(record.getExcelPath()).getFileName().toString();
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(fileName, StandardCharsets.UTF_8).build().toString())
                .body(resource);
    }

}
