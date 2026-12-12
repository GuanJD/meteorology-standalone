package cn.iocoder.meteorology.service;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.meteorology.analysis.model.AnalysisResult;
import cn.iocoder.meteorology.analysis.model.AnalysisStrategy;
import cn.iocoder.meteorology.analysis.model.AnalysisTask;
import cn.iocoder.meteorology.analysis.model.FilterRule;
import cn.iocoder.meteorology.analysis.model.SubRegion;
import cn.iocoder.meteorology.analysis.service.AnalysisService;
import cn.iocoder.meteorology.common.api.PageResult;
import cn.iocoder.meteorology.common.exception.BusinessException;
import cn.iocoder.meteorology.persistence.entity.AnalysisRecordEntity;
import cn.iocoder.meteorology.persistence.entity.AnalysisStrategyEntity;
import cn.iocoder.meteorology.persistence.repository.AnalysisRecordRepository;
import cn.iocoder.meteorology.persistence.repository.AnalysisStrategyRepository;
import cn.iocoder.meteorology.support.JsonSupport;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 分析策略管理服务。
 */
@Service
public class AnalysisStrategyService {

    private static final Logger log = LoggerFactory.getLogger(AnalysisStrategyService.class);

    private static final String STATUS_ENABLED = "0";

    private final AnalysisStrategyRepository strategyRepository;

    private final AnalysisRecordRepository recordRepository;

    private final AnalysisService analysisService = new AnalysisService();

    private final java.util.concurrent.ExecutorService analysisExecutor;

    public AnalysisStrategyService(AnalysisStrategyRepository strategyRepository,
                                   AnalysisRecordRepository recordRepository,
                                   @Qualifier("analysisExecutor") java.util.concurrent.ExecutorService analysisExecutor) {
        this.strategyRepository = strategyRepository;
        this.recordRepository = recordRepository;
        this.analysisExecutor = analysisExecutor;
    }

    public PageResult<AnalysisStrategy> page(String keyword, String status, int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(page - 1, 0), size, Sort.by(Sort.Direction.DESC, "id"));
        Page<AnalysisStrategyEntity> result;
        boolean hasKeyword = StrUtil.isNotBlank(keyword);
        boolean hasStatus = StrUtil.isNotBlank(status);
        if (hasKeyword && hasStatus) {
            result = strategyRepository.findByStrategyNameContainingIgnoreCaseAndStatus(keyword, status, pageable);
        } else if (hasKeyword) {
            result = strategyRepository.findByStrategyNameContainingIgnoreCase(keyword, pageable);
        } else if (hasStatus) {
            result = strategyRepository.findByStatus(status, pageable);
        } else {
            result = strategyRepository.findAll(pageable);
        }
        List<AnalysisStrategy> list = result.getContent().stream()
                .map(this::toModel)
                .collect(Collectors.toList());
        return new PageResult<>(list, result.getTotalElements(), page, size);
    }

    public AnalysisStrategy get(Long id) {
        return toModel(findEntity(id));
    }

    @Transactional
    public AnalysisStrategy create(AnalysisStrategy request) {
        validate(request);
        AnalysisStrategyEntity entity = new AnalysisStrategyEntity();
        entity.setCreateTime(LocalDateTime.now());
        entity.setExecuteStatus("0");
        if (StrUtil.isBlank(entity.getStatus())) {
            entity.setStatus(STATUS_ENABLED);
        }
        apply(entity, request);
        return toModel(strategyRepository.save(entity));
    }

    @Transactional
    public AnalysisStrategy update(Long id, AnalysisStrategy request) {
        validate(request);
        AnalysisStrategyEntity entity = findEntity(id);
        apply(entity, request);
        return toModel(strategyRepository.save(entity));
    }

    @Transactional
    public void delete(Long id) {
        AnalysisStrategyEntity entity = findEntity(id);
        recordRepository.deleteByStrategyId(id);
        strategyRepository.delete(entity);
    }

    @Transactional
    public AnalysisStrategy toggle(Long id, boolean enabled) {
        AnalysisStrategyEntity entity = findEntity(id);
        entity.setStatus(enabled ? STATUS_ENABLED : "1");
        entity.setUpdateTime(LocalDateTime.now());
        return toModel(strategyRepository.save(entity));
    }

    /**
     * 异步执行一次分析。
     *
     * @return 执行记录 ID
     */
    @Transactional
    public Long execute(Long id) {
        AnalysisStrategyEntity entity = findEntity(id);
        if ("1".equals(entity.getExecuteStatus())) {
            throw new BusinessException("该策略正在执行中，请稍后再试");
        }
        AnalysisRecordEntity record = new AnalysisRecordEntity();
        record.setStrategyId(entity.getId());
        record.setStrategyName(entity.getStrategyName());
        record.setModelType(entity.getModelType());
        record.setExecuteStatus("1");
        record.setStartTime(LocalDateTime.now());
        record.setMatchedCount(0);
        record = recordRepository.save(record);

        entity.setExecuteStatus("1");
        entity.setLastRecordId(record.getId());
        entity.setUpdateTime(LocalDateTime.now());
        strategyRepository.save(entity);

        final Long recordId = record.getId();
        final AnalysisStrategy strategy = toModel(entity);
        analysisExecutor.submit(() -> runAnalysis(strategy, recordId));
        return recordId;
    }

    private void runAnalysis(AnalysisStrategy strategy, Long recordId) {
        AnalysisRecordEntity record = recordRepository.findById(recordId).orElse(null);
        if (record == null) {
            return;
        }
        long start = System.currentTimeMillis();
        try {
            AnalysisTask task = analysisService.buildTask(strategy);
            task.setExcelFileName(sanitize(strategy.getStrategyName()));
            AnalysisResult result = analysisService.processSingleTask(task);
            record.setExecuteStatus(result.getExecuteStatus());
            record.setMatchedCount(result.getMatchedMap() == null ? 0 : result.getMatchedMap().size());
            record.setExcelPath(result.getExcelPath());
            record.setMessage(result.getErrorMessage());
            record.setEndTime(LocalDateTime.now());
            recordRepository.save(record);

            AnalysisStrategyEntity entity = strategyRepository.findById(strategy.getId()).orElse(null);
            if (entity != null) {
                entity.setExecuteStatus(result.getExecuteStatus());
                entity.setReportPath(result.getExcelPath());
                entity.setUpdateTime(LocalDateTime.now());
                strategyRepository.save(entity);
            }
            log.info("分析任务完成, strategyId={}, recordId={}, 耗时={}ms", strategy.getId(), recordId,
                    System.currentTimeMillis() - start);
        } catch (Exception e) {
            log.error("分析任务执行失败, strategyId={}, recordId={}", strategy.getId(), recordId, e);
            record.setExecuteStatus("4");
            record.setMessage(e.getMessage());
            record.setEndTime(LocalDateTime.now());
            recordRepository.save(record);
            strategyRepository.findById(strategy.getId()).ifPresent(entity -> {
                entity.setExecuteStatus("4");
                entity.setUpdateTime(LocalDateTime.now());
                strategyRepository.save(entity);
            });
        }
    }

    public PageResult<AnalysisRecordEntity> records(Long strategyId, int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(page - 1, 0), size, Sort.by(Sort.Direction.DESC, "id"));
        Page<AnalysisRecordEntity> result = strategyId == null
                ? recordRepository.findAllByOrderByIdDesc(pageable)
                : recordRepository.findByStrategyIdOrderByIdDesc(strategyId, pageable);
        return new PageResult<>(result.getContent(), result.getTotalElements(), page, size);
    }

    public AnalysisRecordEntity getRecord(Long recordId) {
        return recordRepository.findById(recordId)
                .orElseThrow(() -> new BusinessException("执行记录不存在: " + recordId));
    }

    public AnalysisStrategyEntity findEntity(Long id) {
        return strategyRepository.findById(id)
                .orElseThrow(() -> new BusinessException("分析策略不存在: " + id));
    }

    public long countEnabled() {
        return strategyRepository.countByStatus(STATUS_ENABLED);
    }

    public long countRunning() {
        return recordRepository.countByExecuteStatus("1");
    }

    public long countTotal() {
        return strategyRepository.count();
    }

    private void validate(AnalysisStrategy request) {
        if (request == null || StrUtil.isBlank(request.getStrategyName())) {
            throw new BusinessException("策略名称不能为空");
        }
        if (StrUtil.isBlank(request.getModelType())) {
            throw new BusinessException("请选择气象模型");
        }
    }

    private void apply(AnalysisStrategyEntity entity, AnalysisStrategy request) {
        entity.setStrategyName(request.getStrategyName());
        entity.setModelType(request.getModelType());
        entity.setModelName(request.getModelName());
        if (request.getStatus() != null) {
            entity.setStatus(request.getStatus());
        }
        if (StrUtil.isNotBlank(request.getCreator())) {
            entity.setCreator(request.getCreator());
        }
        if (request.getExecuteStatus() != null && request.getId() == null) {
            entity.setExecuteStatus(request.getExecuteStatus());
        }
        entity.setFilterRuleJson(JsonSupport.toJson(request.getFilterRuleList()));
        entity.setSubRegionJson(JsonSupport.toJson(request.getSubRegion()));
        entity.setFilterTimeJson(JsonSupport.toJson(encodeDates(request.getFilterTime())));
        entity.setUpdateTime(LocalDateTime.now());
    }

    private AnalysisStrategy toModel(AnalysisStrategyEntity entity) {
        AnalysisStrategy model = new AnalysisStrategy();
        model.setId(entity.getId());
        model.setStrategyName(entity.getStrategyName());
        model.setModelType(entity.getModelType());
        model.setModelName(entity.getModelName());
        model.setStatus(entity.getStatus());
        model.setExecuteStatus(entity.getExecuteStatus());
        model.setReportPath(entity.getReportPath());
        model.setCreator(entity.getCreator());
        model.setCreateTime(entity.getCreateTime());
        model.setFilterRuleList(JsonSupport.toList(entity.getFilterRuleJson(), FilterRule.class));
        model.setSubRegion(JsonSupport.toBean(entity.getSubRegionJson(), SubRegion.class));
        model.setFilterTime(decodeDates(JsonSupport.toList(entity.getFilterTimeJson(), String.class)));
        model.setFilterRuleJson(entity.getFilterRuleJson());
        model.setSubRegionJson(entity.getSubRegionJson());
        model.setFilterTimeJson(entity.getFilterTimeJson());
        return model;
    }

    private List<String> encodeDates(List<Date> dates) {
        if (dates == null) {
            return new ArrayList<>();
        }
        return dates.stream().filter(Objects::nonNull)
                .map(DateUtil::formatDateTime)
                .collect(Collectors.toList());
    }

    private List<Date> decodeDates(List<String> values) {
        if (values == null) {
            return new ArrayList<>();
        }
        List<Date> dates = new ArrayList<>();
        for (String value : values) {
            if (StrUtil.isNotBlank(value)) {
                dates.add(DateUtil.parse(value));
            }
        }
        return dates;
    }

    private String sanitize(String name) {
        if (name == null) {
            return "analysis";
        }
        return name.replaceAll("[\\\\/:*?\"<>|]", "_");
    }

}
