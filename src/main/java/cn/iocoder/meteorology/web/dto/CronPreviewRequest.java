package cn.iocoder.meteorology.web.dto;

import cn.iocoder.meteorology.download.model.CronInfo;
import lombok.Data;

/**
 * Cron 预览请求。
 */
@Data
public class CronPreviewRequest {

    private String expression;

    private CronInfo cronInfo;

}
