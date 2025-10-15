package com.tylin.saas.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tylin.saas.system.domain.entity.UserDepartment;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 * 用户部门关联表 Mapper 接口
 * </p>
 *
 * @author reagan
 * @since 2025-01-27
 */
@Mapper
public interface UserDepartmentMapper extends BaseMapper<UserDepartment> {

}
