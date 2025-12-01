package com.tylin.saas.system.mapper;

import com.tylin.saas.system.domain.entity.Role;
import com.mybatisflex.core.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 * 系统角色表 Mapper 接口
 * </p>
 *
 * @author reagan
 * @since 2025-09-12
 */
@Mapper
public interface RoleMapper extends BaseMapper<Role> {

}
