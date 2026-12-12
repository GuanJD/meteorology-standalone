package cn.iocoder.meteorology.service;

import cn.iocoder.meteorology.persistence.entity.AnalysisRecordEntity;
import cn.iocoder.meteorology.persistence.entity.DownloadRecordEntity;
import cn.iocoder.meteorology.persistence.repository.AnalysisRecordRepository;
import cn.iocoder.meteorology.persistence.repository.DownloadRecordRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 首页概览数据服务。
 */
@Service
public class DashboardService {

    private final AnalysisStrategyService analysisStrategyService;

    private final DownloadStrategyService downloadStrategyService;

    private final AnalysisRecordRepository analysisRecordRepository;

    private final DownloadRecordRepository downloadRecordRepository;

    private final WeatherService weatherService;

    private final ConfigService configService;

    public DashboardService(AnalysisStrategyService analysisStrategyService,
                            DownloadStrategyService downloadStrategyService,
                            AnalysisRecordRepository analysisRecordRepository,
                            DownloadRecordRepository downloadRecordRepository,
                            WeatherService weatherService,
                            ConfigService configService) {
        this.analysisStrategyService = analysisStrategyService;
        this.downloadStrategyService = downloadStrategyService;
        this.analysisRecordRepository = analysisRecordRepository;
        this.downloadRecordRepository = downloadRecordRepository;
        this.weatherService = weatherService;
        this.configService = configService;
    }

    public Map<String, Object> summary() {
        Map<String, Object> result = new LinkedHashMap<>();

        Map<String, Object> analysis = new LinkedHashMap<>();
        analysis.put("total", analysisStrategyService.countTotal());
        analysis.put("enabled", analysisStrategyService.countEnabled());
        analysis.put("running", analysisStrategyService.countRunning());
        result.put("analysis", analysis);

        Map<String, Object> download = new LinkedHashMap<>();
        download.put("total", downloadStrategyService.countTotal());
        download.put("enabled", downloadStrategyService.countEnabled());
        download.put("running", downloadStrategyService.countRunning());
        result.put("download", download);

        PageRequest recent = PageRequest.of(0, 5, Sort.by(Sort.Direction.DESC, "id"));
        List<AnalysisRecordEntity> analysisRecords = analysisRecordRepository.findAll(recent).getContent();
        List<DownloadRecordEntity> downloadRecords = downloadRecordRepository.findAll(recent).getContent();
        result.put("recentAnalysisRecords", analysisRecords);
        result.put("recentDownloadRecords", downloadRecords);
        result.put("data", weatherService.dataOverview());
        result.put("config", configService.view());
        return result;
    }

}
