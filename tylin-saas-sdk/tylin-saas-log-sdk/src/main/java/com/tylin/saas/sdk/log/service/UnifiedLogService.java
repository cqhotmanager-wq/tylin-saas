package com.tylin.saas.sdk.log.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.tylin.saas.sdk.log.domain.Log;
import com.tylin.saas.sdk.log.domain.param.LogQueryParam;
import com.tylin.saas.sdk.log.domain.result.LogResult;

/**
 * 统一日志服务接口
 * 
 * <p>提供统一的日志服务接口，根据配置自动选择使用数据库存储还是 Elasticsearch 存储。
 * 支持同时使用两种存储方式，提供灵活的日志管理能力。</p>
 * 
 * <p>主要功能：</p>
 * <ul>
 *   <li>根据配置自动选择存储方式</li>
 *   <li>支持同时使用多种存储方式</li>
 *   <li>提供统一的日志操作接口</li>
 *   <li>支持存储方式的动态切换</li>
 * </ul>
 * 
 * @author reagan
 * @since 2025-01-27
 */
public interface UnifiedLogService {

    /**
     * 保存操作日志
     *
     * @param logEntity 日志实体
     */
    void saveOperationLog(Log logEntity);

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
     * 根据ID获取日志详情
     *
     * @param id 日志ID
     * @return 日志详情
     */
    LogResult getLogDetail(Long id);

    /**
     * 删除日志
     *
     * @param id 日志ID
     * @return 是否成功
     */
    Boolean deleteLog(Long id);

    /**
     * 批量删除日志
     *
     * @param ids 日志ID列表
     * @return 是否成功
     */
    Boolean deleteLogs(Long[] ids);

    /**
     * 清理过期日志
     *
     * @param days 保留天数
     * @return 是否成功
     */
    Boolean cleanExpiredLogs(Integer days);

    /**
     * 获取当前使用的存储方式
     *
     * @return 存储方式名称
     */
    String getCurrentStorageType();
}
