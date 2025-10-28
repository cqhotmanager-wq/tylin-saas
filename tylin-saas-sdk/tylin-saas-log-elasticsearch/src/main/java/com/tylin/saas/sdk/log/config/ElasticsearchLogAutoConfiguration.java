package com.tylin.saas.sdk.log.config;

import com.tylin.saas.sdk.log.service.ElasticsearchLogService;
import com.tylin.saas.sdk.log.service.LogService;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Elasticsearch日志自动配置类
 * 
 * <p>当配置为使用Elasticsearch存储日志时，此配置会被激活。</p>
 * 
 * @author reagan
 * @since 2025-01-27
 */
@Configuration
@ConditionalOnProperty(
    name = "app.log.storage.type", 
    havingValue = "elasticsearch"
)
public class ElasticsearchLogAutoConfiguration {

    /**
     * 注册Elasticsearch日志服务为LogService的实现
     */
    @Bean
    public LogService logService(ElasticsearchLogService elasticsearchLogService) {
        return elasticsearchLogService;
    }
}
