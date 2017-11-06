package com.cwg.egaming.service.config;


import com.cwg.egaming.service.exception.AppAsyncUncaughtExceptionHandler;
import org.springframework.aop.interceptor.AsyncUncaughtExceptionHandler;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.AsyncConfigurer;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 5/9/17
 */
@Configuration
public class AppSyncConfig implements AsyncConfigurer {

    @Value("${async.core.pool.size}")
    private int corePoolSize;

    @Value("${async.max.pool.size}")
    private int maxPoolSize;

    @Value("${async.queue.capacity}")
    private int queueCapacity;

    @Value("${async.name.prefix}")
    private String namePrefix;


    @Bean // This becomes a spring managed bean, rather than calling the initial() method
    @Override
    public Executor getAsyncExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();

        executor.setCorePoolSize(corePoolSize);
        executor.setMaxPoolSize(maxPoolSize);
        executor.setQueueCapacity(queueCapacity);
        executor.setThreadNamePrefix(namePrefix);

        // No need to do executor.initialize() method here
        return executor;
    }

    @Override
    public AsyncUncaughtExceptionHandler getAsyncUncaughtExceptionHandler() {
        return new AppAsyncUncaughtExceptionHandler();
    }
}
