package cn.iocoder.meteorology.support;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;

import java.util.Collections;
import java.util.List;

/**
 * JSON 序列化辅助（使用 Hutool，避免与 Jackson 版本耦合）。
 */
public final class JsonSupport {

    private JsonSupport() {
    }

    public static String toJson(Object value) {
        if (value == null) {
            return null;
        }
        return JSONUtil.toJsonStr(value);
    }

    public static <T> T toBean(String json, Class<T> clazz) {
        if (StrUtil.isBlank(json)) {
            return null;
        }
        return JSONUtil.toBean(json, clazz);
    }

    public static <T> List<T> toList(String json, Class<T> clazz) {
        if (StrUtil.isBlank(json)) {
            return Collections.emptyList();
        }
        return JSONUtil.toList(json, clazz);
    }

}
