package com.tylin.saas.system.mapper;

import com.tylin.saas.system.domain.entity.UserRole;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 * 用户角色关联表 Mapper 接口
 * </p>
 *
 * @author reagan
 * @since 2025-09-12
 */
@Mapper
public interface UserRoleMapper extends BaseMapper<UserRole> {

}
