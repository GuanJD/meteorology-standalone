package cn.iocoder.meteorology.analysis.enums;

import lombok.Getter;

/**
 * 过滤条件枚举。
 */
@Getter
public enum ConditionEnum {

    contains("1", "包含"),

    notContains("2", "不包含"),

    equals("3", "等于"),

    notEquals("4", "不等于"),

    greaterThan("5", "大于"),

    greaterThanOrEqual("6", "大于等于"),

    lessThan("7", "小于"),

    lessThanOrEqual("8", "小于等于"),

    and("1", "并且"),

    or("2", "或者");

    private final String code;

    private final String name;

    ConditionEnum(String code, String name) {
        this.code = code;
        this.name = name;
    }

}
