package com.tylin.saas.sdk.log.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tylin.saas.sdk.log.domain.Log;
import com.tylin.saas.sdk.log.domain.param.LogQueryParam;
import com.tylin.saas.sdk.log.domain.result.LogResult;
import com.tylin.saas.sdk.log.mapper.LogMapper;
import com.tylin.saas.sdk.log.service.ElasticsearchLogService;
import com.tylin.saas.sdk.log.service.UnifiedLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 双存储日志服务实现类
 * 
 * <p>当同时启用数据库和 Elasticsearch 存储时，此服务会被激活。
 * 使用 @ConditionalOnProperty 注解确保只有在两种存储方式都启用时才创建此 Bean。</p>
 * 
 * @author reagan
 * @since 2025-01-27
 */
@Slf4j
@Service
@ConditionalOnProperty(
    name = "app.log.storage.type", 
    havingValue = "dual"
)
public class DualStorageLogServiceImpl implements UnifiedLogService {

    @Autowired
    private LogMapper logMapper;

    @Autowired
    private ElasticsearchLogService elasticsearchLogService;

    private static final String DEFAULT_PRIORITY = "database";

    @Override
    public void saveOperationLog(Log logEntity) {
        try {
            // 根据优先级决定主要存储方式
            if ("elasticsearch".equals(DEFAULT_PRIORITY)) {
                // 优先使用 Elasticsearch
                elasticsearchLogService.saveOperationLog(logEntity);
                // 异步保存到数据库作为备份
                try {
                    logMapper.insert(logEntity);
                } catch (Exception e) {
                    log.warn("备份保存到数据库失败: {}", e.getMessage());
                }
            } else {
                // 优先使用数据库
                logMapper.insert(logEntity);
                // 异步保存到 Elasticsearch 作为备份
                try {
                    elasticsearchLogService.saveOperationLog(logEntity);
                } catch (Exception e) {
                    log.warn("备份保存到 Elasticsearch 失败: {}", e.getMessage());
                }
            }
        } catch (Exception e) {
            log.error("保存操作日志失败: {}", e.getMessage(), e);
            // 如果主要存储方式失败，尝试使用备用存储方式
            saveToFallbackStorage(logEntity, e);
        }
    }

    @Override
    public IPage<LogResult> getLogPage(LogQueryParam param, Integer pageNum, Integer pageSize) {
        try {
            if ("elasticsearch".equals(DEFAULT_PRIORITY)) {
                return elasticsearchLogService.getLogPage(param, pageNum, pageSize);
            } else {
                return getDatabaseLogPage(param, pageNum, pageSize);
            }
        } catch (Exception e) {
            log.error("分页查询日志失败: {}", e.getMessage(), e);
            // 如果主要查询方式失败，尝试使用备用查询方式
            return getLogPageFromFallback(param, pageNum, pageSize, e);
        }
    }

    @Override
    public LogResult getLogDetail(Long id) {
        try {
            if ("elasticsearch".equals(DEFAULT_PRIORITY)) {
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
            } else {
                return getDatabaseLogDetail(id);
            }
        } catch (Exception e) {
            log.error("获取日志详情失败: {}", e.getMessage(), e);
            return getLogDetailFromFallback(id, e);
        }
    }

    @Override
    public Boolean deleteLog(Long id) {
        try {
            boolean result = true;
            result = (logMapper.deleteById(id) > 0) && result;
            result = elasticsearchLogService.deleteLog(id.toString()) && result;
            return result;
        } catch (Exception e) {
            log.error("删除日志失败: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public Boolean deleteLogs(Long[] ids) {
        try {
            boolean result = true;
            result = (logMapper.deleteBatchIds(List.of(ids)) > 0) && result;
            String[] stringIds = new String[ids.length];
            for (int i = 0; i < ids.length; i++) {
                stringIds[i] = ids[i].toString();
            }
            result = elasticsearchLogService.deleteLogs(stringIds) && result;
            return result;
        } catch (Exception e) {
            log.error("批量删除日志失败: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public Boolean cleanExpiredLogs(Integer days) {
        try {
            boolean result = true;
            // 清理数据库过期日志
            LocalDateTime expireTime = LocalDateTime.now().minusDays(days);
            LambdaQueryWrapper<Log> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.lt(Log::getCreateTime, expireTime);
            result = (logMapper.delete(queryWrapper) > 0) && result;
            result = elasticsearchLogService.cleanExpiredLogs(days) && result;
            return result;
        } catch (Exception e) {
            log.error("清理过期日志失败: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public String getCurrentStorageType() {
        return "dual-storage (" + DEFAULT_PRIORITY + " priority)";
    }

    /**
     * 保存到备用存储方式
     */
    private void saveToFallbackStorage(Log logEntity, Exception originalException) {
        try {
            if ("elasticsearch".equals(DEFAULT_PRIORITY)) {
                logMapper.insert(logEntity);
                log.info("主要存储方式失败，已保存到备用存储方式（数据库）");
            } else {
                elasticsearchLogService.saveOperationLog(logEntity);
                log.info("主要存储方式失败，已保存到备用存储方式（Elasticsearch）");
            }
        } catch (Exception e) {
            log.error("备用存储方式也失败，日志丢失: {}", e.getMessage(), e);
            log.error("原始异常: {}", originalException.getMessage(), originalException);
        }
    }

    /**
     * 从备用存储方式获取分页日志
     */
    private IPage<LogResult> getLogPageFromFallback(LogQueryParam param, Integer pageNum, Integer pageSize, Exception originalException) {
        try {
            if ("elasticsearch".equals(DEFAULT_PRIORITY)) {
                log.info("主要查询方式失败，尝试使用备用查询方式（数据库）");
                return getDatabaseLogPage(param, pageNum, pageSize);
            } else {
                log.info("主要查询方式失败，尝试使用备用查询方式（Elasticsearch）");
                return elasticsearchLogService.getLogPage(param, pageNum, pageSize);
            }
        } catch (Exception e) {
            log.error("备用查询方式也失败: {}", e.getMessage(), e);
            log.error("原始异常: {}", originalException.getMessage(), originalException);
        }
        return null;
    }

    /**
     * 从备用存储方式获取日志详情
     */
    private LogResult getLogDetailFromFallback(Long id, Exception originalException) {
        try {
            if ("elasticsearch".equals(DEFAULT_PRIORITY)) {
                log.info("主要查询方式失败，尝试使用备用查询方式（数据库）");
                return getDatabaseLogDetail(id);
            } else {
                log.info("主要查询方式失败，尝试使用备用查询方式（Elasticsearch）");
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
        } catch (Exception e) {
            log.error("备用查询方式也失败: {}", e.getMessage(), e);
            log.error("原始异常: {}", originalException.getMessage(), originalException);
        }
        return null;
    }

    /**
     * 从数据库获取分页日志
     */
    private IPage<LogResult> getDatabaseLogPage(LogQueryParam param, Integer pageNum, Integer pageSize) {
        try {
            // 构建查询条件
            LambdaQueryWrapper<Log> queryWrapper = new LambdaQueryWrapper<>();
            
            if (param.getLogType() != null && !param.getLogType().trim().isEmpty()) {
                queryWrapper.eq(Log::getLogType, param.getLogType());
            }
            
            if (param.getUsername() != null && !param.getUsername().trim().isEmpty()) {
                queryWrapper.eq(Log::getUsername, param.getUsername());
            }
            
            if (param.getStartTime() != null) {
                queryWrapper.ge(Log::getCreateTime, param.getStartTime());
            }
            
            if (param.getEndTime() != null) {
                queryWrapper.le(Log::getCreateTime, param.getEndTime());
            }
            
            if (param.getStatus() != null && !param.getStatus().trim().isEmpty()) {
                queryWrapper.eq(Log::getStatus, param.getStatus());
            }
            
            // 按创建时间倒序排列
            queryWrapper.orderByDesc(Log::getCreateTime);
            
            // 分页查询
            Page<Log> page = new Page<>(pageNum, pageSize);
            IPage<Log> logPage = logMapper.selectPage(page, queryWrapper);
            
            // 转换为结果对象
            List<LogResult> resultList = logPage.getRecords().stream()
                    .map(this::convertToLogResult)
                    .collect(Collectors.toList());
            
            // 创建结果分页对象
            IPage<LogResult> resultPage = new Page<>();
            resultPage.setCurrent(logPage.getCurrent());
            resultPage.setSize(logPage.getSize());
            resultPage.setTotal(logPage.getTotal());
            resultPage.setRecords(resultList);
            
            return resultPage;
        } catch (Exception e) {
            log.error("分页查询数据库日志失败: {}", e.getMessage(), e);
            return new Page<>();
        }
    }

    /**
     * 从数据库获取日志详情
     */
    private LogResult getDatabaseLogDetail(Long id) {
        try {
            Log log = logMapper.selectById(id);
            if (log != null) {
                return convertToLogResult(log);
            }
            return null;
        } catch (Exception e) {
            log.error("获取数据库日志详情失败: {}", e.getMessage(), e);
            return null;
        }
    }

    /**
     * 将 Log 实体转换为 LogResult 结果对象
     */
    private LogResult convertToLogResult(Log log) {
        LogResult logResult = new LogResult();
        BeanUtils.copyProperties(log, logResult);
        return logResult;
    }
}
