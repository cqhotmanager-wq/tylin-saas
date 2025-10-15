package com.tylin.saas.sdk.log.config;

import com.tylin.saas.sdk.log.aspect.OperationLogAspect;
import com.tylin.saas.sdk.log.service.UnifiedLogService;
import com.tylin.saas.sdk.log.service.impl.DatabaseLogServiceImpl;
import com.tylin.saas.sdk.log.service.impl.DualStorageLogServiceImpl;
import com.tylin.saas.sdk.log.service.impl.ElasticsearchUnifiedLogServiceImpl;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 日志功能自动配置类
 * 
 * <p>根据配置自动创建相应的日志服务实现，支持数据库、Elasticsearch 和双存储三种模式。</p>
 * 
 * <p>配置说明：</p>
 * <ul>
 *   <li>app.log.storage.type=database - 使用数据库存储</li>
 *   <li>app.log.storage.type=elasticsearch - 使用 Elasticsearch 存储</li>
 *   <li>app.log.storage.type=dual - 使用双存储模式</li>
 * </ul>
 * 
 * @author reagan
 * @since 2025-01-27
 */
@Configuration
public class LogAutoConfiguration {

    /**
     * 数据库日志服务实现
     * 
     * <p>当配置为 database 或未配置时，使用此实现。</p>
     */
    @Bean
    @ConditionalOnProperty(
        name = "app.log.storage.type", 
        havingValue = "database", 
        matchIfMissing = true
    )
    @ConditionalOnMissingBean(UnifiedLogService.class)
    public UnifiedLogService databaseLogService() {
        return new DatabaseLogServiceImpl();
    }

    /**
     * Elasticsearch 日志服务实现
     * 
     * <p>当配置为 elasticsearch 时，使用此实现。</p>
     */
    @Bean
    @ConditionalOnProperty(
        name = "app.log.storage.type", 
        havingValue = "elasticsearch"
    )
    @ConditionalOnMissingBean(UnifiedLogService.class)
    public UnifiedLogService elasticsearchLogService() {
        return new ElasticsearchUnifiedLogServiceImpl();
    }

    /**
     * 双存储日志服务实现
     * 
     * <p>当配置为 dual 时，使用此实现。</p>
     */
    @Bean
    @ConditionalOnProperty(
        name = "app.log.storage.type", 
        havingValue = "dual"
    )
    @ConditionalOnMissingBean(UnifiedLogService.class)
    public UnifiedLogService dualStorageLogService() {
        return new DualStorageLogServiceImpl();
    }

    /**
     * 操作日志切面
     * 
     * <p>自动创建操作日志切面，用于拦截 @OperationLog 注解的方法。</p>
     */
    @Bean
    @ConditionalOnMissingBean(OperationLogAspect.class)
    public OperationLogAspect operationLogAspect() {
        return new OperationLogAspect();
    }
}
