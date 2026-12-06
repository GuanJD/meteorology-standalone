package cn.iocoder.meteorology.download.service;

import cn.iocoder.meteorology.download.model.DownloadConfig;
import cn.iocoder.meteorology.download.model.DownloadSimpleParam;
import cn.iocoder.meteorology.download.model.DownloadStrategy;
import cn.iocoder.meteorology.download.util.CustomDownloader;
import cn.iocoder.meteorology.download.util.DownloadUrlBuilder;
import cn.iocoder.meteorology.download.util.NcepParameterQuery;
import cn.iocoder.meteorology.download.util.ParameterExcelParser;

import java.io.InputStream;
import java.util.List;

/**
 * 气象数据下载服务（纯 Java，不依赖 Spring / 数据库）。
 */
public class DownloadService {

    /**
     * 根据策略补齐下载配置。
     */
    public DownloadConfig buildDownloadConfig(DownloadStrategy strategy) {
        return DownloadUrlBuilder.buildDownloadConfig(strategy);
    }

    /**
     * 测试下载地址是否可用。
     */
    public boolean testConnect(DownloadStrategy strategy) {
        return DownloadUrlBuilder.testConnect(strategy);
    }

    /**
     * 构建完整下载 URL 列表。
     */
    public DownloadSimpleParam buildFullDownloadURL(DownloadConfig config) {
        return DownloadUrlBuilder.buildFullDownloadURL(config);
    }

    /**
     * 执行下载：构建 URL 并批量下载。
     *
     * @return 本次下载参数（含保存目录与文件列表）
     */
    public DownloadSimpleParam download(DownloadConfig config,
                                        CustomDownloader.ProgressListener listener) throws InterruptedException {
        DownloadSimpleParam param = buildFullDownloadURL(config);
        if (param != null) {
            CustomDownloader.batchDownload(param.getSimpleFiles(), param.getSaveDir(), listener);
        }
        return param;
    }

    /**
     * 解析 NCEP 参数模板 Excel。
     */
    public DownloadConfig importParameters(InputStream inputStream) {
        return ParameterExcelParser.parse(inputStream);
    }

    /**
     * 查询 NCEP GRIB 过滤参数。
     *
     * @param type gfs / wave
     */
    public List<String> queryNcepFilterParams(String type) {
        return NcepParameterQuery.query(type);
    }

    public String buildParamString(List<String> vars) {
        return DownloadUrlBuilder.buildParamString(vars);
    }

    public String buildLevString(List<String> levels) {
        return DownloadUrlBuilder.buildLevString(levels);
    }

    public String buildDownloadCode(String dataType, Long id) {
        return DownloadUrlBuilder.buildDownloadCode(dataType, id);
    }

}
