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
 * <p>提供基于 Elasticsearch 的日志存储和查询服务，支持高性能的日志检索和分析。
 * 与传统的数据库日志服务并行，提供更强大的搜索和分析能力。</p>
 * 
 * <p>主要功能：</p>
 * <ul>
 *   <li>日志的存储和查询操作</li>
 *   <li>支持复杂的搜索条件</li>
 *   <li>支持全文搜索和模糊匹配</li>
 *   <li>支持时间范围查询和聚合分析</li>
 *   <li>支持用户行为分析和性能监控</li>
 * </ul>
 * 
 * @author reagan
 * @since 2025-01-27
 */
public interface ElasticsearchLogService {

    /**
     * 保存操作日志到 Elasticsearch
     *
     * @param logEntity 日志实体
     */
    void saveOperationLog(Log logEntity);

    /**
     * 保存 Elasticsearch 日志文档
     *
     * @param elasticsearchLog Elasticsearch 日志文档
     */
    void saveLog(ElasticsearchLog elasticsearchLog);

    /**
     * 批量保存日志
     *
     * @param logs 日志列表
     */
    void saveLogs(List<ElasticsearchLog> logs);

    /**
     * 根据ID获取日志详情
     *
     * @param id 日志ID
     * @return 日志详情
     */
    ElasticsearchLog getLogById(String id);

    /**
     * 分页查询日志列表
     *
     * @param param 查询参数
     * @param pageNum 页码
     * @param pageSize 页大小
     * @return 日志列表
     */
    IPage<LogResult> getLogPage(LogQueryParam param, Integer pageNum, Integer pageSize);

    /**
     * 根据日志类型查询日志列表
     *
     * @param logType 日志类型
     * @param pageNum 页码
     * @param pageSize 页大小
     * @return 日志列表
     */
    List<ElasticsearchLog> getLogsByType(String logType, int pageNum, int pageSize);

    /**
     * 根据用户名查询日志列表
     *
     * @param username 用户名
     * @param pageNum 页码
     * @param pageSize 页大小
     * @return 日志列表
     */
    List<ElasticsearchLog> getLogsByUsername(String username, int pageNum, int pageSize);

    /**
     * 根据时间范围查询日志列表
     *
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param pageNum 页码
     * @param pageSize 页大小
     * @return 日志列表
     */
    List<ElasticsearchLog> getLogsByTimeRange(LocalDateTime startTime, LocalDateTime endTime, int pageNum, int pageSize);

    /**
     * 根据IP地址查询日志列表
     *
     * @param ip IP地址
     * @param pageNum 页码
     * @param pageSize 页大小
     * @return 日志列表
     */
    List<ElasticsearchLog> getLogsByIp(String ip, int pageNum, int pageSize);

    /**
     * 根据操作状态查询日志列表
     *
     * @param status 操作状态
     * @param pageNum 页码
     * @param pageSize 页大小
     * @return 日志列表
     */
    List<ElasticsearchLog> getLogsByStatus(String status, int pageNum, int pageSize);

    /**
     * 根据模块名称查询日志列表
     *
     * @param module 模块名称
     * @param pageNum 页码
     * @param pageSize 页大小
     * @return 日志列表
     */
    List<ElasticsearchLog> getLogsByModule(String module, int pageNum, int pageSize);

    /**
     * 根据操作描述查询日志列表
     *
     * @param description 操作描述
     * @param pageNum 页码
     * @param pageSize 页大小
     * @return 日志列表
     */
    List<ElasticsearchLog> getLogsByDescription(String description, int pageNum, int pageSize);

    /**
     * 查询慢操作日志
     *
     * @param minExecutionTime 最小执行时间（毫秒）
     * @param pageNum 页码
     * @param pageSize 页大小
     * @return 慢操作日志列表
     */
    List<ElasticsearchLog> getSlowOperations(Long minExecutionTime, int pageNum, int pageSize);

    /**
     * 查询错误日志
     *
     * @param errorMsg 错误信息关键词
     * @param pageNum 页码
     * @param pageSize 页大小
     * @return 错误日志列表
     */
    List<ElasticsearchLog> getErrorLogs(String errorMsg, int pageNum, int pageSize);

    /**
     * 多条件组合查询日志
     *
     * @param logType 日志类型
     * @param username 用户名
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param status 操作状态
     * @param pageNum 页码
     * @param pageSize 页大小
     * @return 日志列表
     */
    List<ElasticsearchLog> getLogsByMultipleConditions(String logType, String username, 
                                                      LocalDateTime startTime, LocalDateTime endTime,
                                                      String status, int pageNum, int pageSize);

    /**
     * 根据用户ID查询用户操作日志
     *
     * @param userId 用户ID
     * @param pageNum 页码
     * @param pageSize 页大小
     * @return 用户操作日志列表
     */
    List<ElasticsearchLog> getLogsByUserId(Long userId, int pageNum, int pageSize);

    /**
     * 根据类名和方法名查询日志
     *
     * @param className 类名
     * @param methodName 方法名
     * @param pageNum 页码
     * @param pageSize 页大小
     * @return 日志列表
     */
    List<ElasticsearchLog> getLogsByClassAndMethod(String className, String methodName, int pageNum, int pageSize);

    /**
     * 删除日志
     *
     * @param id 日志ID
     * @return 是否成功
     */
    Boolean deleteLog(String id);

    /**
     * 批量删除日志
     *
     * @param ids 日志ID列表
     * @return 是否成功
     */
    Boolean deleteLogs(String[] ids);

    /**
     * 清理过期日志
     *
     * @param days 保留天数
     * @return 是否成功
     */
    Boolean cleanExpiredLogs(Integer days);

    /**
     * 统计日志总数
     *
     * @return 日志总数
     */
    long countAll();

    /**
     * 根据条件统计日志数量
     *
     * @param logType 日志类型
     * @param username 用户名
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param status 操作状态
     * @return 日志数量
     */
    long countByConditions(String logType, String username, LocalDateTime startTime, LocalDateTime endTime, String status);
}
