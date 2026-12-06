package cn.iocoder.meteorology.common.util;

/**
 * 简单布尔表达式求值器。
 *
 * <p>原项目使用 Spring SpEL 计算 {@code "true && false || true"} 形式的过滤条件。
 * 这里只实现 {@code &&} 与 {@code ||} 两种运算符，避免引入 Spring 依赖。
 * 运算符优先级与 Java / SpEL 保持一致：{@code &&} 高于 {@code ||}。</p>
 */
public final class BooleanExpressionEvaluator {

    private BooleanExpressionEvaluator() {
    }

    public static boolean evaluate(String expression) {
        if (expression == null || expression.trim().isEmpty()) {
            return false;
        }
        String[] orGroups = expression.split("\\|\\|");
        for (String orGroup : orGroups) {
            if (evaluateAndGroup(orGroup)) {
                return true;
            }
        }
        return false;
    }

    private static boolean evaluateAndGroup(String group) {
        String[] andParts = group.split("&&");
        for (String part : andParts) {
            String token = part.trim();
            if (token.isEmpty()) {
                continue;
            }
            if ("true".equalsIgnoreCase(token)) {
                continue;
            }
            if ("false".equalsIgnoreCase(token)) {
                return false;
            }
            throw new IllegalArgumentException("不支持的布尔表达式片段: " + token);
        }
        return true;
    }

}
