package cn.iocoder.meteorology.download.model;

import lombok.Data;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * 下载配置（从原 DownloadConfigDTO 抽取）。
 */
@Data
public class DownloadConfig implements Serializable {

    private static final long serialVersionUID = 1L;

    private String strategyId;

    private String dataType;

    /** md5(dataType + strategyId) */
    private String code;

    private String baseHost;

    private String modelType;

    private String downloadMethod;

    /** 20250522 */
    private String date;

    /** 06 */
    private String cycle;

    /** atmos */
    private String subdir;

    /** pgrb2sp25 */
    private String pgrb;

    /** geavg.t06z.pgrb2s.0p25.f000 */
    private String file;

    /** ["TMP", "APCP"] */
    private List<String> variables;

    /** ["surface", "2_m_above_ground"] */
    private List<String> levels;

    private Map<String, String> subregion;

    private String filterUrl;

}
