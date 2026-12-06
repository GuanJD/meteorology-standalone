package cn.iocoder.meteorology.analysis.model;

import lombok.Data;

import java.io.Serializable;

/**
 * 分析策略 - 过滤规则。
 */
@Data
public class FilterRule implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 名称 */
    private String name;

    /** code */
    private String code;

    /** 条件（见 ConditionEnum） */
    private String condition;

    /** 值 */
    private String value;

    /** 关联关系：1 并且，2 或者 */
    private String related;

    /** 下标值 */
    private Integer index;

}
