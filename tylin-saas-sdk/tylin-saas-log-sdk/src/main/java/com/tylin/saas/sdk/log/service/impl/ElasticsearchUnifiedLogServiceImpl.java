package com.tylin.saas.sdk.log.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.tylin.saas.sdk.log.domain.Log;
import com.tylin.saas.sdk.log.domain.param.LogQueryParam;
import com.tylin.saas.sdk.log.domain.result.LogResult;
import com.tylin.saas.sdk.log.service.ElasticsearchLogService;
import com.tylin.saas.sdk.log.service.UnifiedLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

/**
 * Elasticsearch 统一日志服务实现类
 * 
 * <p>当配置为使用 Elasticsearch 存储日志时，此服务会被激活。
 * 使用 @ConditionalOnProperty 注解确保只有在配置为 Elasticsearch 存储时才创建此 Bean。</p>
 * 
 * @author reagan
 * @since 2025-01-27
 */
@Slf4j
@Service
@ConditionalOnProperty(
    name = "app.log.storage.type", 
    havingValue = "elasticsearch"
)
public class ElasticsearchUnifiedLogServiceImpl implements UnifiedLogService {

    @Autowired
    private ElasticsearchLogService elasticsearchLogService;

    @Override
    public void saveOperationLog(Log logEntity) {
        elasticsearchLogService.saveOperationLog(logEntity);
    }

    @Override
    public IPage<LogResult> getLogPage(LogQueryParam param, Integer pageNum, Integer pageSize) {
        return elasticsearchLogService.getLogPage(param, pageNum, pageSize);
    }

    @Override
    public LogResult getLogDetail(Long id) {
        var elasticsearchLog = elasticsearchLogService.getLogById(id.toString());
        if (elasticsearchLog != null) {
            LogResult logResult = new LogResult();
            org.springframework.beans.BeanUtils.copyProperties(elasticsearchLog, logResult);
            if (elasticsearchLog.getId() != null) {
                try {
                    logResult.setId(Long.parseLong(elasticsearchLog.getId()));
                } catch (NumberFormatException ex) {
                    log.warn("无法将 Elasticsearch 日志 ID 转换为 Long: {}", elasticsearchLog.getId());
                }
            }
            return logResult;
        }
        return null;
    }

    @Override
    public Boolean deleteLog(Long id) {
        return elasticsearchLogService.deleteLog(id.toString());
    }

    @Override
    public Boolean deleteLogs(Long[] ids) {
        String[] stringIds = new String[ids.length];
        for (int i = 0; i < ids.length; i++) {
            stringIds[i] = ids[i].toString();
        }
        return elasticsearchLogService.deleteLogs(stringIds);
    }

    @Override
    public Boolean cleanExpiredLogs(Integer days) {
        return elasticsearchLogService.cleanExpiredLogs(days);
    }

    @Override
    public String getCurrentStorageType() {
        return "elasticsearch";
    }
}
