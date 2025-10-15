package com.tylin.saas.system.mapper;

import com.tylin.saas.system.domain.entity.Permission;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 * 系统权限表 Mapper 接口
 * </p>
 *
 * @author reagan
 * @since 2025-09-12
 */
@Mapper
public interface PermissionMapper extends BaseMapper<Permission> {

}
