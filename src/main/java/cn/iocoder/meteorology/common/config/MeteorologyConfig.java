package cn.iocoder.meteorology.common.config;

import java.io.File;

/**
 * 气象数据路径与 THREDDS 服务配置。
 *
 * <p>原项目通过 Spring 的 {@code FileResourceConfig} 读取配置，本独立项目改为纯 Java 静态配置，
 * 默认值与旧项目保持一致，可在启动时调用 setter 覆盖。</p>
 */
public final class MeteorologyConfig {

    private static String profile;

    private static String ncepPath;

    private static String ecmwfPath;

    private static String uploadPath;

    private static String threddsHost = "";

    private static boolean autoCreateDirectory = true;

    private MeteorologyConfig() {
    }

    /**
     * 气象数据根目录。
     */
    public static String getProfile() {
        if (profile != null && !profile.isEmpty()) {
            return profile;
        }
        String os = System.getProperty("os.name", "").toUpperCase();
        String path;
        if (os.contains("LINUX")) {
            path = "/data/meteorology/testdata";
        } else if (os.contains("WIN")) {
            path = "D:/data/meteorology";
        } else {
            path = System.getProperty("user.home") + "/meteorology";
        }
        ensureDirExists(path);
        return path;
    }

    public static void setProfile(String profile) {
        MeteorologyConfig.profile = profile;
        MeteorologyConfig.ncepPath = null;
        MeteorologyConfig.ecmwfPath = null;
    }

    /**
     * NCEP 数据目录，默认 {@code {profile}/ncep/}。
     */
    public static String getNcepPath() {
        if (ncepPath != null && !ncepPath.isEmpty()) {
            return ncepPath;
        }
        String path = getProfile() + "/ncep/";
        ensureDirExists(path);
        return path;
    }

    public static void setNcepPath(String ncepPath) {
        MeteorologyConfig.ncepPath = ncepPath;
    }

    /**
     * ECMWF 数据目录，默认 {@code {profile}/ecmwf/}。
     */
    public static String getEcmwfPath() {
        if (ecmwfPath != null && !ecmwfPath.isEmpty()) {
            return ecmwfPath;
        }
        String path = getProfile() + "/ecmwf/";
        ensureDirExists(path);
        return path;
    }

    public static void setEcmwfPath(String ecmwfPath) {
        MeteorologyConfig.ecmwfPath = ecmwfPath;
    }

    /**
     * 分析报告 / 上传文件目录。
     */
    public static String getUploadPath() {
        if (uploadPath != null && !uploadPath.isEmpty()) {
            return uploadPath;
        }
        String os = System.getProperty("os.name", "").toUpperCase();
        String path;
        if (os.contains("LINUX")) {
            path = "/temp/meteorology/upload";
        } else if (os.contains("WIN")) {
            path = "D:/temp/meteorology/upload";
        } else {
            path = System.getProperty("java.io.tmpdir") + "/meteorology/upload";
        }
        ensureDirExists(path);
        return path;
    }

    public static void setUploadPath(String uploadPath) {
        MeteorologyConfig.uploadPath = uploadPath;
    }

    /**
     * THREDDS 服务地址，用于构建 OPeNDAP 下载 URL。
     */
    public static String getThreddsHost() {
        return threddsHost;
    }

    public static void setThreddsHost(String threddsHost) {
        MeteorologyConfig.threddsHost = threddsHost;
    }

    public static boolean isAutoCreateDirectory() {
        return autoCreateDirectory;
    }

    public static void setAutoCreateDirectory(boolean autoCreateDirectory) {
        MeteorologyConfig.autoCreateDirectory = autoCreateDirectory;
    }

    private static void ensureDirExists(String path) {
        if (!autoCreateDirectory || path == null || path.isEmpty()) {
            return;
        }
        File dir = new File(path);
        if (!dir.exists() && !dir.mkdirs()) {
            throw new IllegalStateException("[MeteorologyConfig] 无法创建目录: " + path);
        }
    }

}
