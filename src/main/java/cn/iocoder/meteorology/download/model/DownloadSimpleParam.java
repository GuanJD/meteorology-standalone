package cn.iocoder.meteorology.download.model;

import lombok.Data;
import lombok.experimental.Accessors;

import java.io.File;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 批量下载参数（从原 DownloadSimpleParam 抽取）。
 */
@Data
@Accessors(chain = true)
public class DownloadSimpleParam implements Serializable {

    private static final long serialVersionUID = 1L;

    private List<SimpleFile> simpleFiles;

    private String saveDir;

    private String modelType;

    private Date fileDate;

    private Long strategyId;

    private Long recordId;

    private Long tenantId;

    @Data
    public static class SimpleFile {

        private String fileName;

        private String filePath;

    }

    public void setSaveDir(String saveDir) {
        this.saveDir = saveDir;
        ensureSaveDirExists(saveDir);
    }

    private void ensureSaveDirExists(String path) {
        if (path == null || path.isEmpty()) {
            return;
        }
        File dir = new File(path);
        if (!dir.exists() && !dir.mkdirs()) {
            System.err.println("[DownloadSimpleParam] 无法创建目录: " + path);
        }
    }

}
