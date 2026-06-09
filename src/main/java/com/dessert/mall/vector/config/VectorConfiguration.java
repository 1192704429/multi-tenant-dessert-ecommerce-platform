package com.dessert.mall.vector.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * 向量模块 Spring 配置。
 */
@Configuration
@EnableConfigurationProperties(VectorProperties.class)
@ConditionalOnProperty(prefix = "vector", name = "enabled", havingValue = "true", matchIfMissing = true)
public class VectorConfiguration {
}
