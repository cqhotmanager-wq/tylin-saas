package com.tylin.saas.system.mapper;

import com.tylin.saas.system.domain.entity.RolePermission;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 * 角色权限关联表 Mapper 接口
 * </p>
 *
 * @author reagan
 * @since 2025-09-12
 */
@Mapper
public interface RolePermissionMapper extends BaseMapper<RolePermission> {

}
