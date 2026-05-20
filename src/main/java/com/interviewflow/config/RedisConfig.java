package com.interviewflow.config;

import org.springframework.context.annotation.Configuration;

@Configuration
public class RedisConfig {
    // Redis 已移除，面试上下文改用内存缓存（ConcurrentHashMap）
    // 自用场景无需外部依赖，简化部署
}
