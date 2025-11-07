package com.tylin.saas.sdk.log.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tylin.saas.sdk.log.domain.entity.Log;
import org.apache.ibatis.annotations.Mapper;

/**
 * 日志数据访问层接口
 * 
 * <p>提供日志的数据库操作功能，继承自 MyBatis-Plus 的 BaseMapper，
 * 提供基础的 CRUD 操作。</p>
 * 
 * @author reagan
 * @since 2025-01-27
 */
@Mapper
public interface LogMapper extends BaseMapper<Log> {
}
