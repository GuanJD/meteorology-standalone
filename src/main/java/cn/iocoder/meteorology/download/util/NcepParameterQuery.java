package cn.iocoder.meteorology.download.util;

import cn.iocoder.meteorology.download.constant.DownloadConstants;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * NCEP GRIB 过滤参数查询（从 DownloadParameterServiceImpl#queryNCEPFilterParams 抽取）。
 *
 * <p>原项目使用 Redis 缓存，本独立项目改为进程内缓存。</p>
 */
public final class NcepParameterQuery {

    private static final Logger log = LoggerFactory.getLogger(NcepParameterQuery.class);

    private static final Map<String, List<String>> CACHE = new ConcurrentHashMap<>();

    private NcepParameterQuery() {
    }

    /**
     * 查询 NCEP 参数代码。
     *
     * @param type gfs / wave
     */
    public static List<String> query(String type) {
        String cacheKey = DownloadConstants.GFS.equals(type)
                ? DownloadConstants.NCEP_GFS_PARAMS_CACHE_KEY
                : DownloadConstants.NCEP_WAVE_PARAMS_CACHE_KEY;
        List<String> cached = CACHE.get(cacheKey);
        if (cached != null) {
            return new ArrayList<>(cached);
        }
        try {
            Document doc = null;
            if (DownloadConstants.GFS.equals(type)) {
                doc = Jsoup.connect(DownloadConstants.NCEP_GFS_PARAMS_QUERY_HOST).get();
            } else if (DownloadConstants.WAVE.equals(type)) {
                doc = Jsoup.connect(DownloadConstants.NCEP_WAVE_PARAMS_QUERY_HOST).get();
            }
            if (doc == null) {
                return null;
            }
            Elements spanElements = doc.select("span.vars span");
            List<String> parameterCodes = new ArrayList<>();
            for (Element span : spanElements) {
                parameterCodes.add(span.text());
            }
            CACHE.put(cacheKey, new ArrayList<>(parameterCodes));
            return parameterCodes;
        } catch (IOException e) {
            log.error("查询 NCEP 参数失败: {}", e.getMessage(), e);
        }
        return null;
    }

    public static void clearCache() {
        CACHE.clear();
    }

}
