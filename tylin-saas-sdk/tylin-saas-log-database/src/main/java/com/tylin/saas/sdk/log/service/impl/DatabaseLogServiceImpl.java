package com.tylin.saas.sdk.log.service.impl;

import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.paginate.Page;
import com.tylin.common.util.thread.ThreadPoolManager;
import com.tylin.saas.sdk.log.domain.entity.Log;
import com.tylin.saas.sdk.log.domain.param.LogQueryParam;
import com.tylin.saas.sdk.log.domain.result.LogResult;
import com.tylin.saas.sdk.log.mapper.LogMapper;
import com.tylin.saas.sdk.log.service.DatabaseLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.stream.Collectors;

/**
 * 数据库日志服务实现类
 * 
 * <p>提供基于数据库的日志存储和查询服务实现。</p>
 * 
 * @author reagan
 * @since 2025-01-27
 */
@Slf4j
@Service
public class DatabaseLogServiceImpl implements DatabaseLogService {

    @Resource
    private LogMapper logMapper;

    private ThreadPoolExecutor threadPoolExecutor;

    @PostConstruct
    public void init() {
        threadPoolExecutor = ThreadPoolManager.getThreadPool("database-log-thread", ThreadPoolManager.PoolType.IO_INTENSIVE);
    }

    @PreDestroy
    public void destroy() {
        ThreadPoolManager.shutdownAll();
    }

    @Override
    public void saveOperationLog(Log logEntity) {
        threadPoolExecutor.execute(() -> {
            try {
                logMapper.insert(logEntity);
                log.debug("成功保存日志到数据库: {}", logEntity.getId());
            } catch (Exception e) {
                log.error("保存日志到数据库失败: {}", e.getMessage(), e);
            }
        });
    }

    @Override
    public Page<LogResult> getLogPage(LogQueryParam param, Integer pageNum, Integer pageSize) {
        try {
            // 构建查询条件
            QueryWrapper queryWrapper = QueryWrapper.create();
            
            if (param.getLogType() != null && !param.getLogType().trim().isEmpty()) {
                queryWrapper.where(Log::getLogType).eq(param.getLogType());
            }
            
            if (param.getUsername() != null && !param.getUsername().trim().isEmpty()) {
                queryWrapper.and(Log::getUsername).eq(param.getUsername());
            }
            
            if (param.getStartTime() != null) {
                queryWrapper.and(Log::getCreatedAt).ge(param.getStartTime());
            }
            
            if (param.getEndTime() != null) {
                queryWrapper.and(Log::getCreatedAt).le(param.getEndTime());
            }
            
            if (param.getStatus() != null && !param.getStatus().trim().isEmpty()) {
                queryWrapper.and(Log::getStatus).eq(param.getStatus());
            }
            
            // 按创建时间倒序排列
            queryWrapper.orderBy(Log::getCreatedAt, false);
            
            // 分页查询 - 使用 MyBatis-Flex 的 page 方法
            Page<Log> page = new Page<>(pageNum, pageSize);
            Page<Log> logPage = logMapper.paginate(page, queryWrapper);
            
            // 转换为结果对象
            List<LogResult> resultList = logPage.getRecords().stream()
                    .map(this::convertToLogResult)
                    .collect(Collectors.toList());
            
            // 创建结果分页对象
            Page<LogResult> resultPage = new Page<>(pageNum, pageSize);
            resultPage.setTotalRow(logPage.getTotalRow());
            resultPage.setPageNumber(logPage.getPageNumber());
            resultPage.setPageSize(logPage.getPageSize());
            resultPage.setRecords(resultList);
            
            return resultPage;
        } catch (Exception e) {
            log.error("分页查询数据库日志失败: {}", e.getMessage(), e);
            return new Page<>();
        }
    }

    @Override
    public LogResult getLogDetail(Object id) {
        try {
            Log log = logMapper.selectOneById((Long) id);
            if (log != null) {
                return convertToLogResult(log);
            }
            return null;
        } catch (Exception e) {
            log.error("获取数据库日志详情失败: {}", e.getMessage(), e);
            return null;
        }
    }

    @Override
    public Boolean deleteLog(Object id) {
        try {
            int result = logMapper.deleteById((Long)id);
            log.debug("成功删除数据库日志: {}", id);
            return result > 0;
        } catch (Exception e) {
            log.error("删除数据库日志失败: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public Boolean deleteLogs(Object[] ids) {
        try {
            QueryWrapper queryWrapper = QueryWrapper.create();
            queryWrapper.where(Log::getId).in(List.of(ids));
            int result = logMapper.deleteByQuery(queryWrapper);
            log.debug("成功批量删除 {} 条数据库日志", ids.length);
            return result > 0;
        } catch (Exception e) {
            log.error("批量删除数据库日志失败: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public Boolean cleanExpiredLogs(Integer days) {
        try {
            LocalDateTime expireTime = LocalDateTime.now().minusDays(days);
            QueryWrapper queryWrapper = QueryWrapper.create();
            queryWrapper.where(Log::getCreatedAt).lt(expireTime);
            
            int result = logMapper.deleteByQuery(queryWrapper);
            log.info("成功清理 {} 条过期数据库日志，过期时间: {}", result, expireTime);
            return true;
        } catch (Exception e) {
            log.error("清理过期数据库日志失败: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public String getCurrentStorageType() {
        return "database";
    }

    /**
     * 将 Log 实体转换为 LogResult 结果对象
     *
     * @param log Log 实体
     * @return LogResult 结果对象
     */
    private LogResult convertToLogResult(Log log) {
        LogResult logResult = new LogResult();
        BeanUtils.copyProperties(log, logResult);
        return logResult;
    }
}
