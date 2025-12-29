package com.tylin.saas.system.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.tylin.saas.system.domain.entity.Permission;
import com.tylin.saas.system.domain.param.permission.PermissionCreateParam;
import com.tylin.saas.system.domain.param.permission.PermissionQueryParam;
import com.tylin.saas.system.domain.param.permission.PermissionUpdateParam;
import com.tylin.saas.system.domain.result.permission.PermissionDetailResult;
import com.tylin.saas.system.domain.result.permission.PermissionResult;

import java.util.List;

/**
 * <p>
 * 系统权限表 服务类
 * </p>
 *
 * @author reagan
 * @since 2025-09-12
 */
public interface PermissionService extends IService<Permission>, BaseService {

    /**
     * 创建权限
     *
     * @param param 创建权限参数
     * @return 权限ID
     */
    Long createPermission(PermissionCreateParam param);

    /**
     * 更新权限
     *
     * @param param 更新权限参数
     * @return 是否成功
     */
    Boolean updatePermission(PermissionUpdateParam param);

    /**
     * 删除权限
     *
     * @param id 权限ID
     * @return 是否成功
     */
    Boolean deletePermission(Long id);

    /**
     * 根据ID获取权限详情
     *
     * @param id 权限ID
     * @return 权限详情
     */
    PermissionDetailResult getPermissionDetail(Long id);

    /**
     * 分页查询权限列表
     *
     * @param param 查询参数
     * @param pageNum 页码
     * @param pageSize 页大小
     * @return 权限列表
     */
    IPage<PermissionResult> getPermissionPage(PermissionQueryParam param, Integer pageNum, Integer pageSize);

    /**
     * 根据权限编码获取权限
     *
     * @param permCode 权限编码
     * @return 权限信息
     */
    Permission getPermissionByCode(String permCode);

    /**
     * 检查权限编码是否存在
     *
     * @param permCode 权限编码
     * @return 是否存在
     */
    Boolean existsByPermCode(String permCode);

    /**
     * 检查权限名称是否存在
     *
     * @param permName 权限名称
     * @return 是否存在
     */
    Boolean existsByPermName(String permName);

    /**
     * 获取权限树
     *
     * @return 权限树列表
     */
    List<PermissionResult> getPermissionTree();

    /**
     * 根据父ID获取子权限列表
     *
     * @param parentId 父权限ID
     * @return 子权限列表
     */
    List<PermissionResult> getPermissionsByParentId(Long parentId);

    /**
     * 根据模块获取权限列表
     *
     * @param module 模块名称
     * @return 权限列表
     */
    List<PermissionResult> getPermissionsByModule(String module);

    /**
     * 根据类型获取权限列表
     *
     * @param type 权限类型
     * @return 权限列表
     */
    List<PermissionResult> getPermissionsByType(Integer type);

    /**
     * 获取用户的菜单权限树
     *
     * @param userId 用户ID
     * @return 菜单权限树
     */
    List<PermissionResult> getUserMenuPermissions(Long userId);
}
