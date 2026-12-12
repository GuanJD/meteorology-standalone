package cn.iocoder.meteorology.service;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.meteorology.common.api.PageResult;
import cn.iocoder.meteorology.common.exception.BusinessException;
import cn.iocoder.meteorology.download.model.CronInfo;
import cn.iocoder.meteorology.download.model.DownloadConfig;
import cn.iocoder.meteorology.download.model.DownloadStrategy;
import cn.iocoder.meteorology.download.service.DownloadService;
import cn.iocoder.meteorology.download.util.CronUtil;
import cn.iocoder.meteorology.persistence.entity.DownloadRecordEntity;
import cn.iocoder.meteorology.persistence.entity.DownloadStrategyEntity;
import cn.iocoder.meteorology.persistence.repository.DownloadRecordRepository;
import cn.iocoder.meteorology.persistence.repository.DownloadStrategyRepository;
import cn.iocoder.meteorology.support.DownloadStrategyConverter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 下载策略管理服务。
 */
@Service
public class DownloadStrategyService {

    private static final Logger log = LoggerFactory.getLogger(DownloadStrategyService.class);

    private static final String STATUS_ENABLED = "0";

    private final DownloadStrategyRepository strategyRepository;

    private final DownloadRecordRepository recordRepository;

    private final DownloadExecutionService executionService;

    private final DownloadSchedulerService schedulerService;

    private final DownloadService downloadService = new DownloadService();

    public DownloadStrategyService(DownloadStrategyRepository strategyRepository,
                                   DownloadRecordRepository recordRepository,
                                   DownloadExecutionService executionService,
                                   DownloadSchedulerService schedulerService) {
        this.strategyRepository = strategyRepository;
        this.recordRepository = recordRepository;
        this.executionService = executionService;
        this.schedulerService = schedulerService;
    }

    public PageResult<DownloadStrategy> page(String keyword, String status, int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(page - 1, 0), size, Sort.by(Sort.Direction.DESC, "id"));
        Page<DownloadStrategyEntity> result;
        boolean hasKeyword = StrUtil.isNotBlank(keyword);
        boolean hasStatus = StrUtil.isNotBlank(status);
        if (hasKeyword && hasStatus) {
            result = strategyRepository.findByTaskNameContainingIgnoreCaseAndStatus(keyword, status, pageable);
        } else if (hasKeyword) {
            result = strategyRepository.findByTaskNameContainingIgnoreCase(keyword, pageable);
        } else if (hasStatus) {
            result = strategyRepository.findByStatus(status, pageable);
        } else {
            result = strategyRepository.findAll(pageable);
        }
        List<DownloadStrategy> list = result.getContent().stream()
                .map(this::toModel)
                .collect(Collectors.toList());
        return new PageResult<>(list, result.getTotalElements(), page, size);
    }

    public DownloadStrategy get(Long id) {
        return toModel(findEntity(id));
    }

    @Transactional
    public DownloadStrategy create(DownloadStrategy request) {
        validate(request);
        DownloadStrategyEntity entity = new DownloadStrategyEntity();
        entity.setCreateTime(LocalDateTime.now());
        entity.setExecuteStatus("2");
        DownloadStrategyConverter.apply(entity, request);
        entity = strategyRepository.save(entity);
        entity.setCode(downloadService.buildDownloadCode(entity.getDataType(), entity.getId()));
        entity = strategyRepository.save(entity);
        schedulerService.reschedule(entity);
        return toModel(entity);
    }

    @Transactional
    public DownloadStrategy update(Long id, DownloadStrategy request) {
        validate(request);
        DownloadStrategyEntity entity = findEntity(id);
        DownloadStrategyConverter.apply(entity, request);
        entity.setUpdateTime(LocalDateTime.now());
        entity = strategyRepository.save(entity);
        entity.setCode(downloadService.buildDownloadCode(entity.getDataType(), entity.getId()));
        entity = strategyRepository.save(entity);
        schedulerService.reschedule(entity);
        return toModel(entity);
    }

    @Transactional
    public void delete(Long id) {
        DownloadStrategyEntity entity = findEntity(id);
        schedulerService.cancel(id);
        recordRepository.deleteByStrategyId(id);
        strategyRepository.delete(entity);
    }

    @Transactional
    public DownloadStrategy toggle(Long id, boolean enabled) {
        DownloadStrategyEntity entity = findEntity(id);
        entity.setStatus(enabled ? STATUS_ENABLED : "1");
        entity.setUpdateTime(LocalDateTime.now());
        entity = strategyRepository.save(entity);
        schedulerService.reschedule(entity);
        return toModel(entity);
    }

    public boolean testConnect(Long id) {
        DownloadStrategy strategy = toModel(findEntity(id));
        return downloadService.testConnect(strategy);
    }

    public Long execute(Long id) {
        return executionService.execute(id);
    }

    public PageResult<DownloadRecordEntity> records(Long strategyId, int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(page - 1, 0), size, Sort.by(Sort.Direction.DESC, "id"));
        Page<DownloadRecordEntity> result = strategyId == null
                ? recordRepository.findAllByOrderByIdDesc(pageable)
                : recordRepository.findByStrategyIdOrderByIdDesc(strategyId, pageable);
        return new PageResult<>(result.getContent(), result.getTotalElements(), page, size);
    }

    public DownloadRecordEntity getRecord(Long recordId) {
        return recordRepository.findById(recordId)
                .orElseThrow(() -> new BusinessException("下载记录不存在: " + recordId));
    }

    public DownloadExecutionService.Progress progress(Long recordId) {
        return executionService.progress(recordId);
    }

    public DownloadConfig importParameters(InputStream inputStream) {
        return downloadService.importParameters(inputStream);
    }

    public List<String> queryNcepFilterParams(String type) {
        return downloadService.queryNcepFilterParams(type);
    }

    /**
     * Cron 预览：支持直接传表达式，或传 CronInfo 自动生成。
     */
    public Map<String, Object> cronPreview(String expression, CronInfo cronInfo) {
        String cron = expression;
        if (StrUtil.isBlank(cron) && cronInfo != null) {
            cron = CronUtil.generateCron(cronInfo);
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("cron", cron);
        if (StrUtil.isBlank(cron)) {
            result.put("valid", false);
            result.put("message", "Cron 表达式为空");
            return result;
        }
        boolean valid = CronUtil.isValid(cron);
        result.put("valid", valid);
        if (!valid) {
            result.put("message", CronUtil.getInvalidMessage(cron));
            return result;
        }
        result.put("description", cronInfo == null ? null : safeDescription(cronInfo));
        List<String> nextTimes = new ArrayList<>();
        Date next = CronUtil.getNextExecution(cron);
        if (next != null) {
            nextTimes.add(DateUtil.formatDateTime(next));
            Date cursor = next;
            for (int i = 0; i < 4; i++) {
                Date following = nextAfter(cron, cursor);
                if (following == null) {
                    break;
                }
                nextTimes.add(DateUtil.formatDateTime(following));
                cursor = following;
            }
        }
        result.put("nextTimes", nextTimes);
        return result;
    }

    private Date nextAfter(String cron, Date after) {
        try {
            return new org.quartz.CronExpression(cron).getNextValidTimeAfter(after);
        } catch (Exception e) {
            return null;
        }
    }

    private String safeDescription(CronInfo cronInfo) {
        try {
            return CronUtil.execFrequencyMessage(cronInfo);
        } catch (Exception e) {
            return null;
        }
    }

    public long countEnabled() {
        return strategyRepository.countByStatus(STATUS_ENABLED);
    }

    public long countRunning() {
        return recordRepository.countByExecuteStatus("3");
    }

    public long countTotal() {
        return strategyRepository.count();
    }

    public DownloadStrategyEntity findEntity(Long id) {
        return strategyRepository.findById(id)
                .orElseThrow(() -> new BusinessException("下载策略不存在: " + id));
    }

    private DownloadStrategy toModel(DownloadStrategyEntity entity) {
        DownloadStrategy model = DownloadStrategyConverter.toModel(entity);
        if (model != null && StrUtil.isBlank(model.getNextExecTime()) && StrUtil.isNotBlank(entity.getCronExpression())) {
            model.setNextExecTime(schedulerService.nextExecution(entity.getCronExpression()));
        }
        return model;
    }

    private void validate(DownloadStrategy request) {
        if (request == null || StrUtil.isBlank(request.getTaskName())) {
            throw new BusinessException("任务名称不能为空");
        }
        if (StrUtil.isBlank(request.getModelType())) {
            throw new BusinessException("请选择气象模型");
        }
        if (StrUtil.isBlank(request.getDownloadMethod())) {
            throw new BusinessException("请选择下载方式");
        }
        if (StrUtil.isNotBlank(request.getCronExpression()) && !CronUtil.isValid(request.getCronExpression())) {
            throw new BusinessException("Cron 表达式无效: " + request.getCronExpression());
        }
    }

}
