package com.tylin.saas.sdk.log.repository;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tylin.elastic.repository.ElasticsearchRepository;
import com.tylin.elastic.service.ElasticsearchService;
import com.tylin.saas.sdk.log.domain.ElasticsearchLog;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Elasticsearch 日志仓库类
 * 
 * <p>提供基于 Elasticsearch 的日志存储和查询功能，支持高性能的日志检索和分析。</p>
 * 
 * @author reagan
 * @since 2025-01-27
 */
@Repository
@ConditionalOnProperty(
        name = "app.log.storage.type",
        havingValue = "elasticsearch"
)
public class ElasticsearchLogRepository extends ElasticsearchRepository<ElasticsearchLog> {

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public ElasticsearchLogRepository(ElasticsearchService elasticsearchService, ObjectMapper objectMapper) {
        super(elasticsearchService, objectMapper, ElasticsearchLog.class);
    }

    /**
     * 根据日志类型查询日志列表
     */
    public List<ElasticsearchLog> findByLogType(String logType, int pageNum, int pageSize) {
        QueryBuilder query = QueryBuilders.termQuery("logType", logType);
        return search(query, pageNum, pageSize);
    }

    /**
     * 根据用户名查询日志列表
     */
    public List<ElasticsearchLog> findByUsername(String username, int pageNum, int pageSize) {
        QueryBuilder query = QueryBuilders.termQuery("username", username);
        return search(query, pageNum, pageSize);
    }

    /**
     * 根据时间范围查询日志列表
     */
    public List<ElasticsearchLog> findByTimeRange(LocalDateTime startTime, LocalDateTime endTime, int pageNum, int pageSize) {
        BoolQueryBuilder query = QueryBuilders.boolQuery();
        
        if (startTime != null) {
            query.must(QueryBuilders.rangeQuery("CreatedAt")
                    .gte(startTime.format(DATE_TIME_FORMATTER)));
        }
        
        if (endTime != null) {
            query.must(QueryBuilders.rangeQuery("CreatedAt")
                    .lte(endTime.format(DATE_TIME_FORMATTER)));
        }
        
        return search(query, pageNum, pageSize);
    }

    /**
     * 根据IP地址查询日志列表
     */
    public List<ElasticsearchLog> findByIp(String ip, int pageNum, int pageSize) {
        QueryBuilder query = QueryBuilders.termQuery("ip", ip);
        return search(query, pageNum, pageSize);
    }

    /**
     * 根据操作状态查询日志列表
     */
    public List<ElasticsearchLog> findByStatus(String status, int pageNum, int pageSize) {
        QueryBuilder query = QueryBuilders.termQuery("status", status);
        return search(query, pageNum, pageSize);
    }

    /**
     * 根据模块名称模糊查询日志列表
     */
    public List<ElasticsearchLog> findByModule(String module, int pageNum, int pageSize) {
        QueryBuilder query = QueryBuilders.matchQuery("module", module);
        return search(query, pageNum, pageSize);
    }

    /**
     * 根据操作描述模糊查询日志列表
     */
    public List<ElasticsearchLog> findByDescription(String description, int pageNum, int pageSize) {
        QueryBuilder query = QueryBuilders.matchQuery("description", description);
        return search(query, pageNum, pageSize);
    }

    /**
     * 根据执行时间范围查询慢操作日志
     */
    public List<ElasticsearchLog> findSlowOperations(Long minExecutionTime, int pageNum, int pageSize) {
        QueryBuilder query = QueryBuilders.rangeQuery("executionTime").gte(minExecutionTime);
        return search(query, pageNum, pageSize);
    }

    /**
     * 根据错误信息查询错误日志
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
            query.must(QueryBuilders.rangeQuery("CreatedAt")
                    .gte(startTime.format(DATE_TIME_FORMATTER)));
        }
        
        if (endTime != null) {
            query.must(QueryBuilders.rangeQuery("CreatedAt")
                    .lte(endTime.format(DATE_TIME_FORMATTER)));
        }
        
        if (status != null && !status.trim().isEmpty()) {
            query.must(QueryBuilders.termQuery("status", status));
        }
        
        return search(query, pageNum, pageSize);
    }

    /**
     * 根据用户ID查询用户操作日志
     */
    public List<ElasticsearchLog> findByUserId(Long userId, int pageNum, int pageSize) {
        QueryBuilder query = QueryBuilders.termQuery("userId", userId);
        return search(query, pageNum, pageSize);
    }

    /**
     * 根据类名和方法名查询日志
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
     */
    @Override
    public List<ElasticsearchLog> search(QueryBuilder query, int pageNum, int pageSize) {
        List<ElasticsearchLog> results = super.search(query, pageNum, pageSize);
        // 按创建时间倒序排列
        results.sort((a, b) -> {
            if (a.getCreatedAt() == null && b.getCreatedAt() == null) return 0;
            if (a.getCreatedAt() == null) return 1;
            if (b.getCreatedAt() == null) return -1;
            return b.getCreatedAt().compareTo(a.getCreatedAt());
        });
        return results;
    }

    /**
     * 统计日志总数
     */
    public long countAll() {
        QueryBuilder query = QueryBuilders.matchAllQuery();
        return count(query);
    }

    /**
     * 根据条件统计日志数量
     */
    public long count(QueryBuilder query) {
        List<ElasticsearchLog> results = search(query, 1, Integer.MAX_VALUE);
        return results.size();
    }

    /**
     * 根据多条件统计日志数量
     */
    public long countByMultipleConditions(String logType, String username, 
                                         LocalDateTime startTime, LocalDateTime endTime,
                                         String status) {
        BoolQueryBuilder query = QueryBuilders.boolQuery();
        
        if (logType != null && !logType.trim().isEmpty()) {
            query.must(QueryBuilders.termQuery("logType", logType));
        }
        
        if (username != null && !username.trim().isEmpty()) {
            query.must(QueryBuilders.termQuery("username", username));
        }
        
        if (startTime != null) {
            query.must(QueryBuilders.rangeQuery("CreatedAt")
                    .gte(startTime.format(DATE_TIME_FORMATTER)));
        }
        
        if (endTime != null) {
            query.must(QueryBuilders.rangeQuery("CreatedAt")
                    .lte(endTime.format(DATE_TIME_FORMATTER)));
        }
        
        if (status != null && !status.trim().isEmpty()) {
            query.must(QueryBuilders.termQuery("status", status));
        }
        
        return count(query);
    }
}
