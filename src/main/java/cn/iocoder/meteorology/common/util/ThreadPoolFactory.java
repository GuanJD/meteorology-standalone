package cn.iocoder.meteorology.common.util;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 线程池工厂，替代原项目的 Spring {@code ThreadPoolTaskExecutor}。
 */
public final class ThreadPoolFactory {

    private ThreadPoolFactory() {
    }

    public static ExecutorService createFixed(String namePrefix, int poolSize, int queueCapacity) {
        return create(namePrefix, poolSize, poolSize, queueCapacity, 60);
    }

    public static ExecutorService create(String namePrefix, int corePoolSize, int maxPoolSize,
                                         int queueCapacity, int keepAliveSeconds) {
        ThreadFactory threadFactory = new NamedThreadFactory(namePrefix);
        return new ThreadPoolExecutor(
                corePoolSize,
                maxPoolSize,
                keepAliveSeconds,
                TimeUnit.SECONDS,
                new ArrayBlockingQueue<>(queueCapacity),
                threadFactory,
                new ThreadPoolExecutor.CallerRunsPolicy());
    }

    private static class NamedThreadFactory implements ThreadFactory {

        private final String prefix;

        private final AtomicInteger counter = new AtomicInteger(1);

        private NamedThreadFactory(String prefix) {
            this.prefix = prefix + "-";
        }

        @Override
        public Thread newThread(Runnable runnable) {
            Thread thread = new Thread(runnable, prefix + counter.getAndIncrement());
            thread.setDaemon(true);
            thread.setUncaughtExceptionHandler((t, e) ->
                    System.err.println("线程 " + t.getName() + " 发生未捕获异常: " + e.getMessage()));
            return thread;
        }
    }

}
