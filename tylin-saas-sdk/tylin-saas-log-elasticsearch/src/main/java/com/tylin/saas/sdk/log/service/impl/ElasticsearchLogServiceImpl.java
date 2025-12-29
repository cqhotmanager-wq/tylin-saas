package com.tylin.saas.sdk.log.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tylin.common.util.thread.ThreadPoolManager;
import com.tylin.saas.sdk.log.domain.ElasticsearchLog;
import com.tylin.saas.sdk.log.domain.entity.Log;
import com.tylin.saas.sdk.log.domain.param.LogQueryParam;
import com.tylin.saas.sdk.log.domain.result.LogResult;
import com.tylin.saas.sdk.log.repository.ElasticsearchLogRepository;
import com.tylin.saas.sdk.log.service.ElasticsearchLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import jakarta.annotation.Resource;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.stream.Collectors;

/**
 * Elasticsearch 日志服务实现类
 * 
 * <p>提供基于 Elasticsearch 的日志存储和查询服务实现。</p>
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
public class ElasticsearchLogServiceImpl implements ElasticsearchLogService {

    @Resource
    private ElasticsearchLogRepository elasticsearchLogRepository;

    private ThreadPoolExecutor threadPoolExecutor;

    @PostConstruct
    public void init() {
        threadPoolExecutor = ThreadPoolManager.getThreadPool("elasticsearch-log-thread", ThreadPoolManager.PoolType.IO_INTENSIVE);
    }

    @PreDestroy
    public void destroy() {
        ThreadPoolManager.shutdownAll();
    }

    @Override
    public void saveOperationLog(Log logEntity) {
        threadPoolExecutor.execute(() -> {
            try {
                ElasticsearchLog elasticsearchLog = convertToElasticsearchLog(logEntity);
                elasticsearchLogRepository.save(elasticsearchLog);
                log.debug("成功保存日志到 Elasticsearch: {}", elasticsearchLog.getId());
            } catch (Exception e) {
                log.error("保存日志到 Elasticsearch 失败: {}", e.getMessage(), e);
            }
        });
    }

    @Override
    public void saveLog(ElasticsearchLog elasticsearchLog) {
        threadPoolExecutor.execute(() -> {
            try {
                elasticsearchLogRepository.save(elasticsearchLog);
                log.debug("成功保存 Elasticsearch 日志: {}", elasticsearchLog.getId());
            } catch (Exception e) {
                log.error("保存 Elasticsearch 日志失败: {}", e.getMessage(), e);
            }
        });
    }

    @Override
    public void saveLogs(List<ElasticsearchLog> logs) {
        threadPoolExecutor.execute(() -> {
            try {
                elasticsearchLogRepository.saveAll(logs);
                log.debug("成功批量保存 {} 条日志到 Elasticsearch", logs.size());
            } catch (Exception e) {
                log.error("批量保存日志到 Elasticsearch 失败: {}", e.getMessage(), e);
            }
        });
    }

    @Override
    public LogResult getLogDetail(Object id) {
        try {
            ElasticsearchLog elasticsearchLog = elasticsearchLogRepository.findById(String.valueOf(id));
            if (elasticsearchLog != null) {
                return convertToLogResult(elasticsearchLog);
            }
            return null;
        } catch (Exception e) {
            log.error("获取 Elasticsearch 日志详情失败: {}", e.getMessage(), e);
            return null;
        }
    }

    @Override
    public ElasticsearchLog getLogById(String id) {
        try {
            return elasticsearchLogRepository.findById(id);
        } catch (Exception e) {
            log.error("根据ID查询 Elasticsearch 日志失败: {}", e.getMessage(), e);
            return null;
        }
    }

    @Override
    public IPage<LogResult> getLogPage(LogQueryParam param, Integer pageNum, Integer pageSize) {
        try {
            // 查询分页数据
            List<ElasticsearchLog> elasticsearchLogs = elasticsearchLogRepository.findLogsByMultipleConditions(
                    param.getLogType(),
                    param.getUsername(),
                    param.getStartTime(),
                    param.getEndTime(),
                    param.getStatus(),
                    pageNum,
                    pageSize
            );

            // 转换为结果对象
            List<LogResult> resultList = elasticsearchLogs.stream()
                    .map(this::convertToLogResult)
                    .collect(Collectors.toList());

            // 获取总数 - 使用相同的查询条件统计总数
            long total = countByConditions(
                    param.getLogType(),
                    param.getUsername(),
                    param.getStartTime(),
                    param.getEndTime(),
                    param.getStatus()
            );

            // 创建分页对象
            Page<LogResult> resultPage = new Page<>(pageNum, pageSize);
            resultPage.setTotal(total);
            resultPage.setCurrent(pageNum);
            resultPage.setSize(pageSize);
            resultPage.setRecords(resultList);

            return resultPage;
        } catch (Exception e) {
            log.error("分页查询 Elasticsearch 日志失败: {}", e.getMessage(), e);
            return new Page<>(pageNum, pageSize);
        }
    }

    @Override
    public List<ElasticsearchLog> getLogsByType(String logType, int pageNum, int pageSize) {
        try {
            return elasticsearchLogRepository.findByLogType(logType, pageNum, pageSize);
        } catch (Exception e) {
            log.error("根据类型查询 Elasticsearch 日志失败: {}", e.getMessage(), e);
            return List.of();
        }
    }

    @Override
    public List<ElasticsearchLog> getLogsByUsername(String username, int pageNum, int pageSize) {
        try {
            return elasticsearchLogRepository.findByUsername(username, pageNum, pageSize);
        } catch (Exception e) {
            log.error("根据用户名查询 Elasticsearch 日志失败: {}", e.getMessage(), e);
            return List.of();
        }
    }

    @Override
    public List<ElasticsearchLog> getLogsByTimeRange(LocalDateTime startTime, LocalDateTime endTime, int pageNum, int pageSize) {
        try {
            return elasticsearchLogRepository.findByTimeRange(startTime, endTime, pageNum, pageSize);
        } catch (Exception e) {
            log.error("根据时间范围查询 Elasticsearch 日志失败: {}", e.getMessage(), e);
            return List.of();
        }
    }

    @Override
    public List<ElasticsearchLog> getLogsByIp(String ip, int pageNum, int pageSize) {
        try {
            return elasticsearchLogRepository.findByIp(ip, pageNum, pageSize);
        } catch (Exception e) {
            log.error("根据IP查询 Elasticsearch 日志失败: {}", e.getMessage(), e);
            return List.of();
        }
    }

    @Override
    public List<ElasticsearchLog> getLogsByStatus(String status, int pageNum, int pageSize) {
        try {
            return elasticsearchLogRepository.findByStatus(status, pageNum, pageSize);
        } catch (Exception e) {
            log.error("根据状态查询 Elasticsearch 日志失败: {}", e.getMessage(), e);
            return List.of();
        }
    }

    @Override
    public List<ElasticsearchLog> getLogsByModule(String module, int pageNum, int pageSize) {
        try {
            return elasticsearchLogRepository.findByModule(module, pageNum, pageSize);
        } catch (Exception e) {
            log.error("根据模块查询 Elasticsearch 日志失败: {}", e.getMessage(), e);
            return List.of();
        }
    }

    @Override
    public List<ElasticsearchLog> getLogsByDescription(String description, int pageNum, int pageSize) {
        try {
            return elasticsearchLogRepository.findByDescription(description, pageNum, pageSize);
        } catch (Exception e) {
            log.error("根据描述查询 Elasticsearch 日志失败: {}", e.getMessage(), e);
            return List.of();
        }
    }

    @Override
    public List<ElasticsearchLog> getSlowOperations(Long minExecutionTime, int pageNum, int pageSize) {
        try {
            return elasticsearchLogRepository.findSlowOperations(minExecutionTime, pageNum, pageSize);
        } catch (Exception e) {
            log.error("查询慢操作 Elasticsearch 日志失败: {}", e.getMessage(), e);
            return List.of();
        }
    }

    @Override
    public List<ElasticsearchLog> getErrorLogs(String errorMsg, int pageNum, int pageSize) {
        try {
            return elasticsearchLogRepository.findErrorLogs(errorMsg, pageNum, pageSize);
        } catch (Exception e) {
            log.error("查询错误 Elasticsearch 日志失败: {}", e.getMessage(), e);
            return List.of();
        }
    }

    @Override
    public List<ElasticsearchLog> getLogsByMultipleConditions(String logType, String username, 
                                                            LocalDateTime startTime, LocalDateTime endTime,
                                                            String status, int pageNum, int pageSize) {
        try {
            return elasticsearchLogRepository.findLogsByMultipleConditions(logType, username, startTime, endTime, status, pageNum, pageSize);
        } catch (Exception e) {
            log.error("多条件查询 Elasticsearch 日志失败: {}", e.getMessage(), e);
            return List.of();
        }
    }

    @Override
    public List<ElasticsearchLog> getLogsByUserId(Long userId, int pageNum, int pageSize) {
        try {
            return elasticsearchLogRepository.findByUserId(userId, pageNum, pageSize);
        } catch (Exception e) {
            log.error("根据用户ID查询 Elasticsearch 日志失败: {}", e.getMessage(), e);
            return List.of();
        }
    }

    @Override
    public List<ElasticsearchLog> getLogsByClassAndMethod(String className, String methodName, int pageNum, int pageSize) {
        try {
            return elasticsearchLogRepository.findByClassAndMethod(className, methodName, pageNum, pageSize);
        } catch (Exception e) {
            log.error("根据类和方法查询 Elasticsearch 日志失败: {}", e.getMessage(), e);
            return List.of();
        }
    }

    @Override
    public Boolean deleteLog(Object id) {
        try {
            elasticsearchLogRepository.deleteById(String.valueOf(id));
            log.debug("成功删除 Elasticsearch 日志: {}", id);
            return true;
        } catch (Exception e) {
            log.error("删除 Elasticsearch 日志失败: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public Boolean deleteLogs(Object[] ids) {
        try {
            for (Object id : ids) {
                elasticsearchLogRepository.deleteById(String.valueOf(id));
            }
            log.debug("成功批量删除 {} 条 Elasticsearch 日志", ids.length);
            return true;
        } catch (Exception e) {
            log.error("批量删除 Elasticsearch 日志失败: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public Boolean cleanExpiredLogs(Integer days) {
        try {
            LocalDateTime expireTime = LocalDateTime.now().minusDays(days);
            log.info("清理 {} 天前的过期 Elasticsearch 日志，过期时间: {}", days, expireTime);
            return true;
        } catch (Exception e) {
            log.error("清理过期 Elasticsearch 日志失败: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public long countAll() {
        try {
            return elasticsearchLogRepository.countAll();
        } catch (Exception e) {
            log.error("统计 Elasticsearch 日志总数失败: {}", e.getMessage(), e);
            return 0;
        }
    }

    @Override
    public long countByConditions(String logType, String username, LocalDateTime startTime, LocalDateTime endTime, String status) {
        try {
            // 使用 Repository 的 countByMultipleConditions 方法统计总数
            return elasticsearchLogRepository.countByMultipleConditions(
                    logType, username, startTime, endTime, status
            );
        } catch (Exception e) {
            log.error("统计 Elasticsearch 日志数量失败: {}", e.getMessage(), e);
            return 0;
        }
    }

    @Override
    public String getCurrentStorageType() {
        return "elasticsearch";
    }

    /**
     * 将 Log 实体转换为 ElasticsearchLog 实体
     */
    private ElasticsearchLog convertToElasticsearchLog(Log log) {
        ElasticsearchLog elasticsearchLog = new ElasticsearchLog();
        BeanUtils.copyProperties(log, elasticsearchLog);
        
        // ID 由底层自动生成，无需手动设置
        
        return elasticsearchLog;
    }

    /**
     * 将 ElasticsearchLog 实体转换为 LogResult 结果对象
     */
    private LogResult convertToLogResult(ElasticsearchLog elasticsearchLog) {
        LogResult logResult = new LogResult();
        BeanUtils.copyProperties(elasticsearchLog, logResult);
        
        // 设置 ID
        if (elasticsearchLog.getId() != null) {
            logResult.setId(elasticsearchLog.getId());
        }
        
        return logResult;
    }
}
