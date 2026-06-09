package com.dessert.mall.file_conversion.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

/**
 * 文件转换模块 Spring 配置。
 */
@Configuration
@EnableAsync
@EnableConfigurationProperties(FileConversionProperties.class)
@ConditionalOnProperty(prefix = "file-conversion", name = "enabled", havingValue = "true", matchIfMissing = true)
public class FileConversionConfiguration {

    @Bean("fileConversionExecutor")
    public Executor fileConversionExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(4);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("file-conversion-");
        executor.initialize();
        return executor;
    }
}
