package cn.iocoder.meteorology.download.enums;

import lombok.Getter;

/**
 * 下载方式。
 */
@Getter
public enum DownloadMethod {

    https,

    /** NCEP 支持的 GRIB 过滤下载 */
    grib,

    OpenDAP

}
