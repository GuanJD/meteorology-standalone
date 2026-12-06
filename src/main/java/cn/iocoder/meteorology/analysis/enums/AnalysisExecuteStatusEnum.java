package cn.iocoder.meteorology.analysis.enums;

import lombok.Getter;

/**
 * 分析执行状态。
 */
@Getter
public enum AnalysisExecuteStatusEnum {

    /** 待执行 */
    PENDING("0", "待执行"),

    /** 执行中 */
    RUNNING("1", "执行中"),

    /** 暂无数据 */
    NO_DATA("2", "暂无数据"),

    /** 有数据 */
    HAVE_DATA("3", "有数据");

    private final String code;

    private final String desc;

    AnalysisExecuteStatusEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

}
