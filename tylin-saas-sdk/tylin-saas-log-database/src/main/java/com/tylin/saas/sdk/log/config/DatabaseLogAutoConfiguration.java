package com.tylin.saas.sdk.log.config;

import com.tylin.saas.sdk.log.service.DatabaseLogService;
import com.tylin.saas.sdk.log.service.LogService;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 数据库日志自动配置类
 * 
 * <p>当配置为使用数据库存储日志时，此配置会被激活。</p>
 * 
 * @author reagan
 * @since 2025-01-27
 */
@Configuration
@ConditionalOnProperty(
    name = "app.log.storage.type", 
    havingValue = "database", 
    matchIfMissing = true
)
@MapperScan("com.tylin.saas.sdk.log.mapper")
public class DatabaseLogAutoConfiguration {

    /**
     * 注册数据库日志服务为LogService的实现
     */
    @Bean
    public LogService logService(DatabaseLogService databaseLogService) {
        return databaseLogService;
    }
}
