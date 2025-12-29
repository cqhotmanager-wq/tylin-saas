package com.tylin.saas.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tylin.saas.system.domain.entity.Department;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 * 组织架构表 Mapper 接口
 * </p>
 *
 * @author reagan
 * @since 2025-01-27
 */
@Mapper
public interface DepartmentMapper extends BaseMapper<Department> {

}
