package cn.iocoder.meteorology.service;

import cn.iocoder.meteorology.common.config.MeteorologyConfig;
import cn.iocoder.meteorology.common.exception.BusinessException;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.io.File;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * 报告 / 数据文件访问服务，限制只能访问气象配置目录下的文件，防止任意文件读取。
 */
@Service
public class FileStorageService {

    public Resource load(String path) {
        if (path == null || path.isBlank()) {
            throw new BusinessException("文件路径不能为空");
        }
        File file = new File(path).getAbsoluteFile();
        if (!file.exists() || !file.isFile()) {
            throw new BusinessException("文件不存在: " + path);
        }
        if (!isAllowed(file)) {
            throw new BusinessException("无权访问该文件: " + path);
        }
        return new FileSystemResource(file);
    }

    private boolean isAllowed(File file) {
        Path target = file.toPath().normalize();
        List<Path> roots = new ArrayList<>();
        roots.add(new File(MeteorologyConfig.getUploadPath()).getAbsoluteFile().toPath().normalize());
        roots.add(new File(MeteorologyConfig.getNcepPath()).getAbsoluteFile().toPath().normalize());
        roots.add(new File(MeteorologyConfig.getEcmwfPath()).getAbsoluteFile().toPath().normalize());
        for (Path root : roots) {
            if (target.startsWith(root)) {
                return true;
            }
        }
        return false;
    }

}
