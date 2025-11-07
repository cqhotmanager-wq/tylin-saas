package com.tylin.saas.sdk.log.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.tylin.saas.sdk.log.domain.entity.Log;
import com.tylin.saas.sdk.log.domain.param.LogQueryParam;
import com.tylin.saas.sdk.log.domain.result.LogResult;

/**
 * 统一日志服务接口
 * 
 * <p>提供统一的日志服务接口，具体的实现由不同的存储模块提供。
 * 支持数据库存储和Elasticsearch存储两种方式。</p>
 * 
 * <p>主要功能：</p>
 * <ul>
 *   <li>保存操作日志</li>
 *   <li>分页查询日志列表</li>
 *   <li>根据ID获取日志详情</li>
 *   <li>删除日志和批量删除</li>
 *   <li>清理过期日志</li>
 *   <li>获取当前存储方式</li>
 * </ul>
 * 
 * @author reagan
 * @since 2025-01-27
 */
public interface LogService {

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
    LogResult getLogDetail(Object id);

    /**
     * 删除日志
     *
     * @param id 日志ID
     * @return 是否成功
     */
    Boolean deleteLog(Object id);

    /**
     * 批量删除日志
     *
     * @param ids 日志ID列表
     * @return 是否成功
     */
    Boolean deleteLogs(Object[] ids);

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
