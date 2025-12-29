package com.tylin.saas.system.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.tylin.saas.system.domain.entity.User;
import com.tylin.saas.system.domain.param.user.*;
import com.tylin.saas.system.domain.result.user.UserDetailResult;
import com.tylin.saas.system.domain.result.user.UserResult;

import java.util.List;

/**
 * <p>
 * 系统用户表 服务类
 * </p>
 *
 * @author reagan
 * @since 2025-09-12
 */
public interface UserService extends IService<User>, BaseService {

    /**
     * 创建用户
     *
     * @param param 创建用户参数
     * @return 用户ID
     */
    Long createUser(UserCreateParam param);

    /**
     * 更新用户
     *
     * @param param 更新用户参数
     * @return 是否成功
     */
    Boolean updateUser(UserUpdateParam param);

    /**
     * 删除用户
     *
     * @param id 用户ID
     * @return 是否成功
     */
    Boolean deleteUser(Long id);

    /**
     * 根据ID获取用户详情
     *
     * @param id 用户ID
     * @return 用户详情
     */
    UserDetailResult getUserDetail(Long id);

    /**
     * 分页查询用户列表
     *
     * @param param 查询参数
     * @param pageNum 页码
     * @param pageSize 页大小
     * @return 用户列表
     */
    IPage<UserResult> getUserPage(UserQueryParam param, Integer pageNum, Integer pageSize);

    /**
     * 根据用户名获取用户
     *
     * @param username 用户名
     * @return 用户信息
     */
    User getUserByUsername(String username);

    /**
     * 检查用户名是否存在
     *
     * @param username 用户名
     * @return 是否存在
     */
    Boolean existsByUsername(String username);

    /**
     * 检查邮箱是否存在
     *
     * @param email 邮箱
     * @return 是否存在
     */
    Boolean existsByEmail(String email);

    /**
     * 检查手机号是否存在
     *
     * @param phone 手机号
     * @return 是否存在
     */
    Boolean existsByPhone(String phone);

    /**
     * 启用/禁用用户
     *
     * @param param 修改状态
     * @return 是否成功
     */
    Boolean updateUserStatus(UserStatusParam param);

    /**
     * 重置用户密码
     *
     * @param param 修改密码对象
     * @return 是否成功
     */
    Boolean resetPassword(UserRestPasswordParam param);


    /**
     * 获取用户的角色列表
     *
     * @param userId 用户ID
     * @return 角色ID列表
     */
    Long[] getUserRoles(Long userId);

    /**
     * 移除用户角色
     *
     * @param userId 用户ID
     * @param roleId 角色ID
     * @return 是否成功
     */
    Boolean removeUserRole(Long userId, Long roleId);

    /**
     * 获取用户的角色列表
     * @param userId 用户ID
     * @return 角色编码列表
     */
    List<String> getUserRoleCode(Long userId);

    /**
     * 获取用户的权限列表
     * @param userId 用户ID
     * @return 权限编码列表
     */
    List<String> getUserPermissions(Long userId);
}
