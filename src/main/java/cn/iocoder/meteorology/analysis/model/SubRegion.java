package cn.iocoder.meteorology.analysis.model;

import lombok.Data;

import java.io.Serializable;

/**
 * 选定区域。
 */
@Data
public class SubRegion implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 最高纬度 */
    private String topLat;

    /** 底部纬度 */
    private String bottomLat;

    /** 左经度 */
    private String leftLon;

    /** 右经度 */
    private String rightLon;

}
