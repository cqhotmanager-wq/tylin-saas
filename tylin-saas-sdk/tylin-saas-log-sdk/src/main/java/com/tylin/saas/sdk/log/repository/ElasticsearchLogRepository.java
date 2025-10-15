package com.tylin.saas.sdk.log.repository;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tylin.elastic.repository.ElasticsearchRepository;
import com.tylin.elastic.service.ElasticsearchService;
import com.tylin.saas.sdk.log.domain.ElasticsearchLog;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Elasticsearch 日志仓库类
 * 
 * <p>提供基于 Elasticsearch 的日志存储和查询功能，支持高性能的日志检索和分析。
 * 继承自 ElasticsearchRepository，提供基础的 CRUD 操作，并扩展了日志特有的查询方法。</p>
 * 
 * <p>主要功能：</p>
 * <ul>
 *   <li>日志的增删改查操作</li>
 *   <li>支持多条件组合查询</li>
 *   <li>支持时间范围查询</li>
 *   <li>支持用户行为分析</li>
 *   <li>支持性能监控查询</li>
 * </ul>
 * 
 * @author reagan
 * @since 2025-01-27
 */
@Repository
public class ElasticsearchLogRepository extends ElasticsearchRepository<ElasticsearchLog> {

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public ElasticsearchLogRepository(ElasticsearchService elasticsearchService, ObjectMapper objectMapper) {
        super(elasticsearchService, objectMapper, ElasticsearchLog.class);
    }

    /**
     * 根据日志类型查询日志列表
     *
     * @param logType 日志类型
     * @param pageNum 页码
     * @param pageSize 页大小
     * @return 日志列表
     */
    public List<ElasticsearchLog> findByLogType(String logType, int pageNum, int pageSize) {
        QueryBuilder query = QueryBuilders.termQuery("logType", logType);
        return search(query, pageNum, pageSize);
    }

    /**
     * 根据用户名查询日志列表
     *
     * @param username 用户名
     * @param pageNum 页码
     * @param pageSize 页大小
     * @return 日志列表
     */
    public List<ElasticsearchLog> findByUsername(String username, int pageNum, int pageSize) {
        QueryBuilder query = QueryBuilders.termQuery("username", username);
        return search(query, pageNum, pageSize);
    }

    /**
     * 根据时间范围查询日志列表
     *
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param pageNum 页码
     * @param pageSize 页大小
     * @return 日志列表
     */
    public List<ElasticsearchLog> findByTimeRange(LocalDateTime startTime, LocalDateTime endTime, int pageNum, int pageSize) {
        BoolQueryBuilder query = QueryBuilders.boolQuery();
        
        if (startTime != null) {
            query.must(QueryBuilders.rangeQuery("createTime")
                    .gte(startTime.format(DATE_TIME_FORMATTER)));
        }
        
        if (endTime != null) {
            query.must(QueryBuilders.rangeQuery("createTime")
                    .lte(endTime.format(DATE_TIME_FORMATTER)));
        }
        
        return search(query, pageNum, pageSize);
    }

    /**
     * 根据IP地址查询日志列表
     *
     * @param ip IP地址
     * @param pageNum 页码
     * @param pageSize 页大小
     * @return 日志列表
     */
    public List<ElasticsearchLog> findByIp(String ip, int pageNum, int pageSize) {
        QueryBuilder query = QueryBuilders.termQuery("ip", ip);
        return search(query, pageNum, pageSize);
    }

    /**
     * 根据操作状态查询日志列表
     *
     * @param status 操作状态
     * @param pageNum 页码
     * @param pageSize 页大小
     * @return 日志列表
     */
    public List<ElasticsearchLog> findByStatus(String status, int pageNum, int pageSize) {
        QueryBuilder query = QueryBuilders.termQuery("status", status);
        return search(query, pageNum, pageSize);
    }

    /**
     * 根据模块名称模糊查询日志列表
     *
     * @param module 模块名称
     * @param pageNum 页码
     * @param pageSize 页大小
     * @return 日志列表
     */
    public List<ElasticsearchLog> findByModule(String module, int pageNum, int pageSize) {
        QueryBuilder query = QueryBuilders.matchQuery("module", module);
        return search(query, pageNum, pageSize);
    }

    /**
     * 根据操作描述模糊查询日志列表
     *
     * @param description 操作描述
     * @param pageNum 页码
     * @param pageSize 页大小
     * @return 日志列表
     */
    public List<ElasticsearchLog> findByDescription(String description, int pageNum, int pageSize) {
        QueryBuilder query = QueryBuilders.matchQuery("description", description);
        return search(query, pageNum, pageSize);
    }

    /**
     * 根据执行时间范围查询慢操作日志
     *
     * @param minExecutionTime 最小执行时间（毫秒）
     * @param pageNum 页码
     * @param pageSize 页大小
     * @return 慢操作日志列表
     */
    public List<ElasticsearchLog> findSlowOperations(Long minExecutionTime, int pageNum, int pageSize) {
        QueryBuilder query = QueryBuilders.rangeQuery("executionTime").gte(minExecutionTime);
        return search(query, pageNum, pageSize);
    }

    /**
     * 根据错误信息查询错误日志
     *
     * @param errorMsg 错误信息关键词
     * @param pageNum 页码
     * @param pageSize 页大小
     * @return 错误日志列表
     */
    public List<ElasticsearchLog> findErrorLogs(String errorMsg, int pageNum, int pageSize) {
        BoolQueryBuilder query = QueryBuilders.boolQuery();
        query.must(QueryBuilders.termQuery("status", "FAILURE"));
        
        if (errorMsg != null && !errorMsg.trim().isEmpty()) {
            query.must(QueryBuilders.matchQuery("errorMsg", errorMsg));
        }
        
        return search(query, pageNum, pageSize);
    }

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
    public List<ElasticsearchLog> findLogsByMultipleConditions(String logType, String username, 
                                                              LocalDateTime startTime, LocalDateTime endTime,
                                                              String status, int pageNum, int pageSize) {
        BoolQueryBuilder query = QueryBuilders.boolQuery();
        
        if (logType != null && !logType.trim().isEmpty()) {
            query.must(QueryBuilders.termQuery("logType", logType));
        }
        
        if (username != null && !username.trim().isEmpty()) {
            query.must(QueryBuilders.termQuery("username", username));
        }
        
        if (startTime != null) {
            query.must(QueryBuilders.rangeQuery("createTime")
                    .gte(startTime.format(DATE_TIME_FORMATTER)));
        }
        
        if (endTime != null) {
            query.must(QueryBuilders.rangeQuery("createTime")
                    .lte(endTime.format(DATE_TIME_FORMATTER)));
        }
        
        if (status != null && !status.trim().isEmpty()) {
            query.must(QueryBuilders.termQuery("status", status));
        }
        
        return search(query, pageNum, pageSize);
    }

    /**
     * 根据用户ID查询用户操作日志
     *
     * @param userId 用户ID
     * @param pageNum 页码
     * @param pageSize 页大小
     * @return 用户操作日志列表
     */
    public List<ElasticsearchLog> findByUserId(Long userId, int pageNum, int pageSize) {
        QueryBuilder query = QueryBuilders.termQuery("userId", userId);
        return search(query, pageNum, pageSize);
    }

    /**
     * 根据类名和方法名查询日志
     *
     * @param className 类名
     * @param methodName 方法名
     * @param pageNum 页码
     * @param pageSize 页大小
     * @return 日志列表
     */
    public List<ElasticsearchLog> findByClassAndMethod(String className, String methodName, int pageNum, int pageSize) {
        BoolQueryBuilder query = QueryBuilders.boolQuery();
        
        if (className != null && !className.trim().isEmpty()) {
            query.must(QueryBuilders.termQuery("className", className));
        }
        
        if (methodName != null && !methodName.trim().isEmpty()) {
            query.must(QueryBuilders.termQuery("methodName", methodName));
        }
        
        return search(query, pageNum, pageSize);
    }

    /**
     * 重写搜索方法，添加默认排序
     *
     * @param query 查询条件
     * @param pageNum 页码
     * @param pageSize 页大小
     * @return 日志列表
     */
    @Override
    public List<ElasticsearchLog> search(QueryBuilder query, int pageNum, int pageSize) {
        // 使用父类的搜索方法，然后手动排序
        List<ElasticsearchLog> results = super.search(query, pageNum, pageSize);
        // 按创建时间倒序排列
        results.sort((a, b) -> {
            if (a.getCreateTime() == null && b.getCreateTime() == null) return 0;
            if (a.getCreateTime() == null) return 1;
            if (b.getCreateTime() == null) return -1;
            return b.getCreateTime().compareTo(a.getCreateTime());
        });
        return results;
    }

    /**
     * 统计日志总数
     *
     * @return 日志总数
     */
    public long countAll() {
        QueryBuilder query = QueryBuilders.matchAllQuery();
        return count(query);
    }

    /**
     * 根据条件统计日志数量
     *
     * @param query 查询条件
     * @return 日志数量
     */
    public long count(QueryBuilder query) {
        // 简化实现，返回搜索结果的数量
        List<ElasticsearchLog> results = search(query, 1, Integer.MAX_VALUE);
        return results.size();
    }
}
