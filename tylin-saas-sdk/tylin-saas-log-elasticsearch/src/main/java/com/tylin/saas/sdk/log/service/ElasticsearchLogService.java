package com.tylin.saas.sdk.log.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.tylin.saas.sdk.log.domain.ElasticsearchLog;
import com.tylin.saas.sdk.log.domain.Log;
import com.tylin.saas.sdk.log.domain.param.LogQueryParam;
import com.tylin.saas.sdk.log.domain.result.LogResult;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Elasticsearch 日志服务接口
 * 
 * <p>提供基于 Elasticsearch 的日志存储和查询服务，支持高性能的日志检索和分析。</p>
 * 
 * @author reagan
 * @since 2025-01-27
 */
public interface ElasticsearchLogService extends LogService {

    /**
     * 保存 Elasticsearch 日志文档
     */
    void saveLog(ElasticsearchLog elasticsearchLog);

    /**
     * 批量保存日志
     */
    void saveLogs(List<ElasticsearchLog> logs);

    /**
     * 根据ID获取日志详情
     */
    ElasticsearchLog getLogById(String id);

    /**
     * 根据日志类型查询日志列表
     */
    List<ElasticsearchLog> getLogsByType(String logType, int pageNum, int pageSize);

    /**
     * 根据用户名查询日志列表
     */
    List<ElasticsearchLog> getLogsByUsername(String username, int pageNum, int pageSize);

    /**
     * 根据时间范围查询日志列表
     */
    List<ElasticsearchLog> getLogsByTimeRange(LocalDateTime startTime, LocalDateTime endTime, int pageNum, int pageSize);

    /**
     * 根据IP地址查询日志列表
     */
    List<ElasticsearchLog> getLogsByIp(String ip, int pageNum, int pageSize);

    /**
     * 根据操作状态查询日志列表
     */
    List<ElasticsearchLog> getLogsByStatus(String status, int pageNum, int pageSize);

    /**
     * 根据模块名称查询日志列表
     */
    List<ElasticsearchLog> getLogsByModule(String module, int pageNum, int pageSize);

    /**
     * 根据操作描述查询日志列表
     */
    List<ElasticsearchLog> getLogsByDescription(String description, int pageNum, int pageSize);

    /**
     * 查询慢操作日志
     */
    List<ElasticsearchLog> getSlowOperations(Long minExecutionTime, int pageNum, int pageSize);

    /**
     * 查询错误日志
     */
    List<ElasticsearchLog> getErrorLogs(String errorMsg, int pageNum, int pageSize);

    /**
     * 多条件组合查询日志
     */
    List<ElasticsearchLog> getLogsByMultipleConditions(String logType, String username, 
                                                      LocalDateTime startTime, LocalDateTime endTime,
                                                      String status, int pageNum, int pageSize);

    /**
     * 根据用户ID查询用户操作日志
     */
    List<ElasticsearchLog> getLogsByUserId(Long userId, int pageNum, int pageSize);

    /**
     * 根据类名和方法名查询日志
     */
    List<ElasticsearchLog> getLogsByClassAndMethod(String className, String methodName, int pageNum, int pageSize);

    /**
     * 统计日志总数
     */
    long countAll();

    /**
     * 根据条件统计日志数量
     */
    long countByConditions(String logType, String username, LocalDateTime startTime, LocalDateTime endTime, String status);
}
