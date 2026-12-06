package cn.iocoder.meteorology.analysis.model;

import cn.iocoder.meteorology.analysis.enums.AnalysisExecuteStatusEnum;
import lombok.Data;

import java.io.Serializable;
import java.util.Map;

/**
 * 分析执行结果。
 */
@Data
public class AnalysisResult implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 坐标 -> 变量 -> 气象值 */
    private Map<String, Map<String, Float>> matchedMap;

    /** 生成的 Excel 路径（无数据时为 null） */
    private String excelPath;

    /** 执行状态 */
    private String executeStatus = AnalysisExecuteStatusEnum.PENDING.getCode();

    /** 错误信息 */
    private String errorMessage;

    public boolean hasData() {
        return matchedMap != null && !matchedMap.isEmpty();
    }

}
