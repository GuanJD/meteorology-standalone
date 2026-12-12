package cn.iocoder.meteorology.config;

import cn.iocoder.meteorology.common.util.ThreadPoolFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.ExecutorService;

/**
 * 异步任务线程池配置。
 */
@Configuration
public class AsyncConfig {

    @Bean(name = "analysisExecutor", destroyMethod = "shutdown")
    public ExecutorService analysisExecutor(MeteorologyProperties properties) {
        return ThreadPoolFactory.createFixed("analysis-task", properties.getAsyncPoolSize(), 500);
    }

    @Bean(name = "downloadExecutor", destroyMethod = "shutdown")
    public ExecutorService downloadExecutor(MeteorologyProperties properties) {
        return ThreadPoolFactory.createFixed("download-task", Math.max(2, properties.getAsyncPoolSize() / 2), 500);
    }

}
