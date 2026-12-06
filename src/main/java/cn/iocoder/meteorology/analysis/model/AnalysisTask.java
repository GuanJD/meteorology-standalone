package cn.iocoder.meteorology.analysis.model;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 异步分析任务（从 SyncQueueAnalysisTask 抽取）。
 */
@Data
public class AnalysisTask implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long analysisId;

    private String modelType;

    private String code;

    private String excelFileName;

    private String startLon = "115.000";

    private String endLon = "125.000";

    private String startLat = "30.000";

    private String endLat = "40.000";

    private String[] vars;

    private List<String> filterFile;

    private List<FilterRule> filterRule;

}
