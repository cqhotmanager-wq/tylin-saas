package com.tylin.saas.system.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.tylin.saas.system.domain.entity.Role;
import com.tylin.saas.system.domain.param.role.RoleCreateParam;
import com.tylin.saas.system.domain.param.role.RoleQueryParam;
import com.tylin.saas.system.domain.param.role.RoleStatusParam;
import com.tylin.saas.system.domain.param.role.RoleUpdateParam;
import com.tylin.saas.system.domain.result.role.RoleDetailResult;
import com.tylin.saas.system.domain.result.role.RoleResult;

/**
 * <p>
 * 系统角色表 服务类
 * </p>
 *
 * @author reagan
 * @since 2025-09-12
 */
public interface RoleService extends IService<Role>, BaseService {

    /**
     * 创建角色
     *
     * @param param 创建角色参数
     * @return 角色ID
     */
    Long createRole(RoleCreateParam param);

    /**
     * 更新角色
     *
     * @param param 更新角色参数
     * @return 是否成功
     */
    Boolean updateRole(RoleUpdateParam param);

    /**
     * 删除角色
     *
     * @param id 角色ID
     * @return 是否成功
     */
    Boolean deleteRole(Long id);

    /**
     * 根据ID获取角色详情
     *
     * @param id 角色ID
     * @return 角色详情
     */
    RoleDetailResult getRoleDetail(Long id);

    /**
     * 分页查询角色列表
     *
     * @param param 查询参数
     * @param pageNum 页码
     * @param pageSize 页大小
     * @return 角色列表
     */
    IPage<RoleResult> getRolePage(RoleQueryParam param, Integer pageNum, Integer pageSize);

    /**
     * 根据角色编码获取角色
     *
     * @param roleCode 角色编码
     * @return 角色信息
     */
    Role getRoleByCode(String roleCode);

    /**
     * 检查角色编码是否存在
     *
     * @param roleCode 角色编码
     * @return 是否存在
     */
    Boolean existsByRoleCode(String roleCode);

    /**
     * 检查角色名称是否存在
     *
     * @param roleName 角色名称
     * @return 是否存在
     */
    Boolean existsByRoleName(String roleName);

    /**
     * 启用/禁用角色
     *
     * @param param 状态参数
     * @return 是否成功
     */
    Boolean updateRoleStatus(RoleStatusParam param);


    /**
     * 获取角色的权限列表
     *
     * @param roleId 角色ID
     * @return 权限ID列表
     */
    Long[] getRolePermissions(Long roleId);
}
