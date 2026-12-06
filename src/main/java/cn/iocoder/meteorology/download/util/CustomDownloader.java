package cn.iocoder.meteorology.download.util;

import cn.iocoder.meteorology.common.exception.ModelDataNotReadyException;
import cn.iocoder.meteorology.download.model.DownloadSimpleParam;
import org.apache.http.HttpEntity;
import org.apache.http.HttpStatus;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpHead;
import org.apache.http.config.SocketConfig;
import org.apache.http.conn.ssl.TrustAllStrategy;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.impl.conn.PoolingHttpClientConnectionManager;
import org.apache.http.ssl.SSLContexts;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.net.ssl.SSLContext;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.RandomAccessFile;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 气象文件下载器（从原 CustomDownloader 抽取）。
 *
 * <p>支持：预检 URL、断点续传、磁盘空间检查、失败重试、进度回调、批量并发下载。</p>
 */
public final class CustomDownloader {

    private static final int CORE_THREADS = 2;

    private static final int MAX_THREADS = 4;

    private static final int QUEUE_SIZE = 500;

    private static final int TIMEOUT_MS = 30_000;

    private static final long MAX_FILE_SIZE = 2L * 1024 * 1024 * 1024;

    private static final int MAX_RETRIES = 3;

    private static final long MIN_DISK_FREE = 3L * 1024 * 1024 * 1024;

    private static final String USER_AGENT = "Custom-Downloader/1.0";

    private static final Logger log = LoggerFactory.getLogger(CustomDownloader.class);

    private static final PoolingHttpClientConnectionManager connManager;

    private static final CloseableHttpClient httpClient;

    private static final ExecutorService pool;

    static {
        connManager = new PoolingHttpClientConnectionManager();
        connManager.setMaxTotal(50);
        connManager.setDefaultMaxPerRoute(10);
        connManager.setDefaultSocketConfig(SocketConfig.custom().setSoTimeout(TIMEOUT_MS).build());

        SSLContext sslContext = null;
        try {
            sslContext = SSLContexts.custom().loadTrustMaterial(TrustAllStrategy.INSTANCE).build();
        } catch (Exception e) {
            log.warn("创建跳过 SSL 校验的上下文失败: " + e.getMessage());
        }

        RequestConfig requestConfig = RequestConfig.custom()
                .setConnectTimeout(TIMEOUT_MS)
                .setSocketTimeout(TIMEOUT_MS)
                .build();

        httpClient = HttpClients.custom()
                .setConnectionManager(connManager)
                .setDefaultRequestConfig(requestConfig)
                .setSSLContext(sslContext)
                .setSSLHostnameVerifier((hostname, session) -> true)
                .setUserAgent(USER_AGENT)
                .build();

        pool = new ThreadPoolExecutor(
                CORE_THREADS,
                MAX_THREADS,
                60L, TimeUnit.SECONDS,
                new ArrayBlockingQueue<>(QUEUE_SIZE),
                new ThreadFactory() {
                    private final AtomicInteger count = new AtomicInteger(0);

                    @Override
                    public Thread newThread(Runnable r) {
                        Thread t = new Thread(r, "custom-download-" + count.incrementAndGet());
                        t.setDaemon(true);
                        return t;
                    }
                },
                new ThreadPoolExecutor.CallerRunsPolicy());
    }

    private CustomDownloader() {
    }

    /**
     * 下载进度回调。
     */
    public interface ProgressListener {
        void onProgress(String url, long bytesDownloaded, long totalBytes, boolean done);
    }

    /**
     * 预检下载地址。HTTP 404 表示模型数据尚未发布。
     */
    public static boolean preCheckDownloadUrl(String url) {
        HttpHead head = new HttpHead(url);
        int status;
        try (CloseableHttpResponse response = httpClient.execute(head)) {
            status = response.getStatusLine().getStatusCode();
        } catch (Exception e) {
            log.warn("PreCheck exception: " + e.getMessage() + " url=" + url);
            return false;
        }
        if (status == HttpStatus.SC_NOT_FOUND) {
            throw new ModelDataNotReadyException("气象模型数据暂未发布: " + url);
        }
        if (status != HttpStatus.SC_OK && status != HttpStatus.SC_PARTIAL_CONTENT) {
            log.warn("PreCheck failed: status=" + status + " url=" + url);
            return false;
        }
        return true;
    }

    /**
     * 单文件下载（带磁盘空间检查、异常清理、重试、断点续传、进度回调）。
     */
    public static void downloadFile(String url, File destFile, ProgressListener listener) throws IOException {
        String tmpFileName = destFile.getName() + ".part";
        File tmpFile = new File(destFile.getParentFile(), tmpFileName);
        int attempt = 0;
        boolean success = false;
        while (attempt < MAX_RETRIES && !success) {
            attempt++;
            try {
                long usable = destFile.getParentFile().getUsableSpace();
                if (usable < MIN_DISK_FREE + MAX_FILE_SIZE) {
                    throw new IOException("磁盘空间不足，可用: " + usable + " bytes");
                }
                long existingSize = tmpFile.exists() ? tmpFile.length() : 0L;
                long total = existingSize;
                HttpGet httpGet = new HttpGet(url);
                if (existingSize > 0) {
                    httpGet.setHeader("Range", "bytes=" + existingSize + "-");
                }
                try (CloseableHttpResponse response = httpClient.execute(httpGet)) {
                    int status = response.getStatusLine().getStatusCode();
                    if (status != 200 && status != 206) {
                        throw new IOException("下载失败: " + url + " status: " + status);
                    }
                    // 服务端未按 Range 返回时，必须从头覆盖，避免文件损坏
                    boolean resumed = existingSize > 0 && status == 206;
                    if (!resumed) {
                        existingSize = 0L;
                        total = 0L;
                    }
                    HttpEntity entity = response.getEntity();
                    if (entity != null) {
                        try (InputStream in = entity.getContent();
                             RandomAccessFile raf = new RandomAccessFile(tmpFile, "rw")) {
                            if (!resumed) {
                                raf.setLength(0L);
                            }
                            raf.seek(existingSize);
                            byte[] buffer = new byte[8192];
                            int len;
                            while ((len = in.read(buffer)) != -1) {
                                total += len;
                                if (total > MAX_FILE_SIZE) {
                                    throw new IOException("文件过大: " + url + " > " + MAX_FILE_SIZE + " bytes");
                                }
                                raf.write(buffer, 0, len);
                                if (listener != null) {
                                    listener.onProgress(url, total, -1, false);
                                }
                            }
                        }
                    }
                }
                Files.move(tmpFile.toPath(), destFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
                log.info("Download success: " + destFile.getAbsolutePath());
                if (listener != null) {
                    listener.onProgress(url, total, total, true);
                }
                success = true;
            } catch (Exception e) {
                log.warn("Download failed (attempt " + attempt + "): " + url + " - " + e.getMessage());
                if (tmpFile.exists() && !tmpFile.delete()) {
                    log.warn("临时文件删除失败: " + tmpFile.getAbsolutePath());
                }
                if (attempt >= MAX_RETRIES) {
                    throw new IOException("Download failed after " + MAX_RETRIES + " attempts: " + url, e);
                }
                try {
                    Thread.sleep(2000L * attempt);
                } catch (InterruptedException ignored) {
                    Thread.currentThread().interrupt();
                }
            }
        }
    }

    /**
     * 批量下载（多线程，带进度回调）。已存在的文件会跳过。
     */
    public static void batchDownload(List<DownloadSimpleParam.SimpleFile> simpleFiles,
                                     String saveDir, ProgressListener listener) throws InterruptedException {
        if (simpleFiles == null || simpleFiles.isEmpty()) {
            return;
        }
        CountDownLatch latch = new CountDownLatch(simpleFiles.size());
        for (DownloadSimpleParam.SimpleFile simpleFile : simpleFiles) {
            pool.submit(() -> {
                String fileName = simpleFile.getFileName();
                File dest = new File(saveDir, fileName);
                if (dest.exists()) {
                    log.warn("File already exists: {}", dest.getAbsolutePath());
                    latch.countDown();
                    return;
                }
                try {
                    downloadFile(simpleFile.getFilePath(), dest, listener);
                } catch (Exception e) {
                    log.error("Failed: " + fileName + " " + e.getMessage());
                } finally {
                    latch.countDown();
                }
            });
        }
        boolean finished = latch.await(1, TimeUnit.DAYS);
        if (!finished) {
            log.error("Batch download did not finish in 1 day!");
        }
    }

    /**
     * 优雅关闭资源（如需在应用退出时调用）。
     */
    public static void close() {
        try {
            pool.shutdown();
            pool.awaitTermination(1, TimeUnit.MINUTES);
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        }
        try {
            httpClient.close();
            connManager.shutdown();
        } catch (IOException ignored) {
            // ignore
        }
    }

}
