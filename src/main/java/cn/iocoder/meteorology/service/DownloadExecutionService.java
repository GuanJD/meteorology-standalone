package cn.iocoder.meteorology.service;

import cn.iocoder.meteorology.common.exception.BusinessException;
import cn.iocoder.meteorology.download.model.DownloadConfig;
import cn.iocoder.meteorology.download.model.DownloadSimpleParam;
import cn.iocoder.meteorology.download.model.DownloadStrategy;
import cn.iocoder.meteorology.download.service.DownloadService;
import cn.iocoder.meteorology.download.util.CustomDownloader;
import cn.iocoder.meteorology.persistence.entity.DownloadRecordEntity;
import cn.iocoder.meteorology.persistence.entity.DownloadStrategyEntity;
import cn.iocoder.meteorology.persistence.repository.DownloadRecordRepository;
import cn.iocoder.meteorology.persistence.repository.DownloadStrategyRepository;
import cn.iocoder.meteorology.support.DownloadStrategyConverter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.io.File;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 下载任务执行服务：负责异步下载、进度跟踪与执行记录落库。
 */
@Service
public class DownloadExecutionService {

    private static final Logger log = LoggerFactory.getLogger(DownloadExecutionService.class);

    private final DownloadStrategyRepository strategyRepository;

    private final DownloadRecordRepository recordRepository;

    private final ExecutorService downloadExecutor;

    private final DownloadService downloadService = new DownloadService();

    private final Map<Long, Progress> progressMap = new ConcurrentHashMap<>();

    public DownloadExecutionService(DownloadStrategyRepository strategyRepository,
                                    DownloadRecordRepository recordRepository,
                                    @Qualifier("downloadExecutor") ExecutorService downloadExecutor) {
        this.strategyRepository = strategyRepository;
        this.recordRepository = recordRepository;
        this.downloadExecutor = downloadExecutor;
    }

    /**
     * 异步执行一次下载。
     *
     * @return 执行记录 ID
     */
    public Long execute(Long strategyId) {
        DownloadStrategyEntity entity = strategyRepository.findById(strategyId)
                .orElseThrow(() -> new BusinessException("下载策略不存在: " + strategyId));
        if ("3".equals(entity.getExecuteStatus())) {
            throw new BusinessException("该下载任务正在执行中，请稍后再试");
        }
        DownloadRecordEntity record = new DownloadRecordEntity();
        record.setStrategyId(entity.getId());
        record.setStrategyName(entity.getTaskName());
        record.setModelType(entity.getModelType());
        record.setExecuteStatus("3");
        record.setStartTime(LocalDateTime.now());
        record.setTotalFiles(0);
        record.setDownloadedFiles(0);
        record = recordRepository.save(record);

        entity.setExecuteStatus("3");
        entity.setExecNum((entity.getExecNum() == null ? 0 : entity.getExecNum()) + 1);
        entity.setExecTime(LocalDateTime.now());
        entity.setLastRecordId(record.getId());
        entity.setUpdateTime(LocalDateTime.now());
        strategyRepository.save(entity);

        Long recordId = record.getId();
        downloadExecutor.submit(() -> run(entity.getId(), recordId));
        return recordId;
    }

    private void run(Long strategyId, Long recordId) {
        DownloadRecordEntity record = recordRepository.findById(recordId).orElse(null);
        DownloadStrategyEntity entity = strategyRepository.findById(strategyId).orElse(null);
        if (record == null || entity == null) {
            return;
        }
        long start = System.currentTimeMillis();
        try {
            DownloadStrategy strategy = DownloadStrategyConverter.toModel(entity);
            DownloadConfig config = downloadService.buildDownloadConfig(strategy);
            config.setStrategyId(String.valueOf(strategyId));
            config.setCode(strategy.getCode());
            config.setDataType(strategy.getDataType());
            DownloadSimpleParam param = downloadService.buildFullDownloadURL(config);
            if (param == null || param.getSimpleFiles() == null || param.getSimpleFiles().isEmpty()) {
                throw new BusinessException("未能构建下载地址，请检查模型类型与下载方式");
            }
            int total = param.getSimpleFiles().size();
            record.setTotalFiles(total);
            record.setSaveDir(param.getSaveDir());
            recordRepository.save(record);

            Progress progress = new Progress(total);
            progressMap.put(recordId, progress);
            AtomicInteger finished = new AtomicInteger(0);
            ConcurrentLinkedQueue<String> failed = new ConcurrentLinkedQueue<>();

            CustomDownloader.ProgressListener listener = (url, bytesDownloaded, totalBytes, done) -> {
                if (!done) {
                    return;
                }
                int current = finished.incrementAndGet();
                progress.setDownloaded(current);
                synchronized (record) {
                    record.setDownloadedFiles(current);
                    recordRepository.save(record);
                }
                File dest = new File(param.getSaveDir(), fileNameFromUrl(url));
                if (!dest.exists()) {
                    failed.add(dest.getName());
                }
            };

            CustomDownloader.batchDownload(param.getSimpleFiles(), param.getSaveDir(), listener);

            // 统计实际落盘文件，兜底处理已存在被跳过的情况
            int existed = 0;
            for (DownloadSimpleParam.SimpleFile file : param.getSimpleFiles()) {
                if (new File(param.getSaveDir(), file.getFileName()).exists()) {
                    existed++;
                }
            }
            record.setDownloadedFiles(existed);
            if (existed >= total) {
                record.setExecuteStatus("0");
                record.setMessage("下载完成，共 " + total + " 个文件");
                entity.setExecuteStatus("0");
            } else {
                record.setExecuteStatus("1");
                record.setMessage("下载完成，成功 " + existed + "/" + total + " 个文件"
                        + (failed.isEmpty() ? "" : "，失败示例: " + String.join(", ", failed)));
                entity.setExecuteStatus("1");
            }
            progress.setStatus(record.getExecuteStatus());
            progress.setMessage(record.getMessage());
            log.info("下载任务完成, strategyId={}, recordId={}, 成功={}/{}, 耗时={}ms", strategyId, recordId,
                    existed, total, System.currentTimeMillis() - start);
        } catch (Exception e) {
            log.error("下载任务执行失败, strategyId={}, recordId={}", strategyId, recordId, e);
            record.setExecuteStatus("1");
            record.setMessage("下载失败: " + e.getMessage());
            entity.setExecuteStatus("1");
            Progress progress = progressMap.get(recordId);
            if (progress != null) {
                progress.setStatus("1");
                progress.setMessage(record.getMessage());
            }
        } finally {
            record.setEndTime(LocalDateTime.now());
            recordRepository.save(record);
            entity.setUpdateTime(LocalDateTime.now());
            strategyRepository.save(entity);
        }
    }

    private String fileNameFromUrl(String url) {
        if (url == null) {
            return "";
        }
        String value = url;
        int query = value.indexOf('?');
        if (query >= 0) {
            value = value.substring(0, query);
        }
        int index = value.lastIndexOf('/');
        return index >= 0 ? value.substring(index + 1) : value;
    }

    /**
     * 查询实时进度，优先返回内存进度，其次返回数据库记录。
     */
    public Progress progress(Long recordId) {
        Progress progress = progressMap.get(recordId);
        if (progress != null) {
            return progress;
        }
        DownloadRecordEntity record = recordRepository.findById(recordId)
                .orElseThrow(() -> new BusinessException("下载记录不存在: " + recordId));
        Progress fallback = new Progress(record.getTotalFiles() == null ? 0 : record.getTotalFiles());
        fallback.setDownloaded(record.getDownloadedFiles() == null ? 0 : record.getDownloadedFiles());
        fallback.setStatus(record.getExecuteStatus());
        fallback.setMessage(record.getMessage());
        return fallback;
    }

    public static class Progress {

        private int total;

        private int downloaded;

        private String status = "3";

        private String message;

        public Progress() {
        }

        public Progress(int total) {
            this.total = total;
        }

        public int getTotal() {
            return total;
        }

        public void setTotal(int total) {
            this.total = total;
        }

        public int getDownloaded() {
            return downloaded;
        }

        public void setDownloaded(int downloaded) {
            this.downloaded = downloaded;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }

    }

}
