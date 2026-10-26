package com.portfolio.ticketing.core.configuration;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.repository.configuration.EnableRedisRepositories;

@Configuration
@EnableRedisRepositories(basePackages = "com.portfolio.ticketing.auth")
public class RedisConfig {
}
