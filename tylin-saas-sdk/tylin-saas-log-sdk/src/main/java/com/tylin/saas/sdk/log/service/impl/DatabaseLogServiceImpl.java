package com.tylin.saas.sdk.log.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tylin.common.util.thread.ThreadPoolManager;
import com.tylin.saas.sdk.log.domain.Log;
import com.tylin.saas.sdk.log.domain.param.LogQueryParam;
import com.tylin.saas.sdk.log.domain.result.LogResult;
import com.tylin.saas.sdk.log.mapper.LogMapper;
import com.tylin.saas.sdk.log.service.UnifiedLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.stream.Collectors;

/**
 * 数据库日志服务实现类
 * 
 * <p>当配置为使用数据库存储日志时，此服务会被激活。
 * 使用 @ConditionalOnProperty 注解确保只有在配置为数据库存储时才创建此 Bean。</p>
 * 
 * @author reagan
 * @since 2025-01-27
 */
@Slf4j
@Service
@ConditionalOnProperty(
    name = "app.log.storage.type", 
    havingValue = "database", 
    matchIfMissing = true
)
public class DatabaseLogServiceImpl implements UnifiedLogService {

    @Autowired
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
    public IPage<LogResult> getLogPage(LogQueryParam param, Integer pageNum, Integer pageSize) {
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

    @Override
    public LogResult getLogDetail(Long id) {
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

    @Override
    public Boolean deleteLog(Long id) {
        try {
            int result = logMapper.deleteById(id);
            log.debug("成功删除数据库日志: {}", id);
            return result > 0;
        } catch (Exception e) {
            log.error("删除数据库日志失败: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public Boolean deleteLogs(Long[] ids) {
        try {
            int result = logMapper.deleteBatchIds(List.of(ids));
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
            LambdaQueryWrapper<Log> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.lt(Log::getCreateTime, expireTime);
            
            int result = logMapper.delete(queryWrapper);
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
