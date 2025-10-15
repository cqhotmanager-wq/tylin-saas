package com.tylin.saas.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.tylin.common.constant.HttpStatus;
import com.tylin.common.exception.ServiceException;
import com.tylin.common.exception.user.UserEmailExistsException;
import com.tylin.common.exception.user.UserNotExistsException;
import com.tylin.common.exception.user.UserPhoneExistsException;
import com.tylin.common.exception.user.UserUsernameExistsException;
import com.tylin.saas.system.domain.converter.UserConverter;
import com.tylin.saas.system.domain.entity.Permission;
import com.tylin.saas.system.domain.entity.Role;
import com.tylin.saas.system.domain.entity.RolePermission;
import com.tylin.saas.system.domain.entity.User;
import com.tylin.saas.system.domain.entity.UserRole;
import com.tylin.saas.system.domain.param.user.*;
import com.tylin.saas.system.domain.result.user.UserDetailResult;
import com.tylin.saas.system.domain.result.user.UserResult;
import com.tylin.saas.system.mapper.PermissionMapper;
import com.tylin.saas.system.mapper.RoleMapper;
import com.tylin.saas.system.mapper.RolePermissionMapper;
import com.tylin.saas.system.mapper.UserMapper;
import com.tylin.saas.system.mapper.UserRoleMapper;
import com.tylin.saas.system.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * <p>
 * 系统用户表 服务实现类
 * </p>
 *
 * @author reagan
 * @since 2025-09-12
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Autowired
    private UserRoleMapper userRoleMapper;

    @Autowired
    private RoleMapper roleMapper;

    @Autowired
    private RolePermissionMapper rolePermissionMapper;

    @Autowired
    private PermissionMapper permissionMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createUser(UserCreateParam param) {
        // 检查用户名是否已存在
        if (existsByUsername(param.getUsername())) {
            throw new ServiceException("用户名已存在", HttpStatus.ERROR);
        }

        // 检查邮箱是否已存在
        if (existsByEmail(param.getEmail())) {
            throw new ServiceException("邮箱已存在", HttpStatus.ERROR);
        }

        // 检查手机号是否已存在
        if (existsByPhone(param.getPhone())) {
            throw new ServiceException("手机号已存在", HttpStatus.ERROR);
        }

        // 检查密码确认
        if (!param.getPassword().equals(param.getConfirmPassword())) {
            throw new ServiceException("两次输入的密码不一致", HttpStatus.ERROR);
        }

        // 转换为实体对象
        User user = UserConverter.toEntity(param);

        // 加密密码
        user.setPassword(passwordEncoder.encode(param.getPassword()));

        // 设置默认状态
        user.setStatus(1);

        // 设置逻辑删除默认值
        user.setIsDeleted(0);

        // 设置部门ID（如果未选择部门，默认为0）
        if (param.getDepartmentId() == null) {
            user.setDepartmentId(0L);
        } else {
            user.setDepartmentId(param.getDepartmentId());
        }

        // 保存用户
        this.save(user);

        // 分配角色
        if (param.getRoleIds() != null && param.getRoleIds().length > 0) {
            assignRoles(user.getId(), param.getRoleIds());
        }

        return user.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateUser(UserUpdateParam param) {
        // 检查用户是否存在
        User existUser = this.getById(param.getId());
        if (existUser == null) {
            throw new UserNotExistsException();
        }

        // 检查用户名是否被其他用户使用
        if (StringUtils.hasText(param.getUsername()) && !param.getUsername().equals(existUser.getUsername())) {
            if (existsByUsername(param.getUsername())) {
                throw new UserUsernameExistsException();
            }
        }

        // 检查邮箱是否被其他用户使用
        if (StringUtils.hasText(param.getEmail()) && !param.getEmail().equals(existUser.getEmail())) {
            if (existsByEmail(param.getEmail())) {
                throw new UserEmailExistsException();
            }
        }

        // 检查手机号是否被其他用户使用
        if (StringUtils.hasText(param.getPhone()) && !param.getPhone().equals(existUser.getPhone())) {
            if (existsByPhone(param.getPhone())) {
                throw new UserPhoneExistsException();
            }
        }

        // 转换为实体对象
        User user = UserConverter.toEntity(param);

        // 保持原有密码
        user.setPassword(existUser.getPassword());

        // 设置状态
        if (param.getStatus() != null) {
            user.setStatus(param.getStatus());
        }

        // 设置部门ID（如果未选择部门，默认为0）
        if (param.getDepartmentId() != null) {
            user.setDepartmentId(param.getDepartmentId());
        }

        return this.updateById(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean deleteUser(Long id) {
        // 检查用户是否存在
        User user = this.getById(id);
        if (user == null) {
            throw new UserNotExistsException();
        }

        // 逻辑删除
        return this.removeById(id);
    }

    @Override
    public UserDetailResult getUserDetail(Long id) {
        User user = this.getById(id);
        if (user == null) {
            throw new UserNotExistsException();
        }

        return UserConverter.toDetailResult(user);
    }

    @Override
    public IPage<UserResult> getUserPage(UserQueryParam param, Integer pageNum, Integer pageSize) {
        // 构建查询条件
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(param.getUsername())) {
            queryWrapper.like(User::getUsername, param.getUsername());
        }
        if (StringUtils.hasText(param.getRealName())) {
            queryWrapper.like(User::getRealName, param.getRealName());
        }
        if (StringUtils.hasText(param.getEmail())) {
            queryWrapper.like(User::getEmail, param.getEmail());
        }
        if (StringUtils.hasText(param.getPhone())) {
            queryWrapper.like(User::getPhone, param.getPhone());
        }
        if (param.getStatus() != null) {
            queryWrapper.eq(User::getStatus, param.getStatus());
        }
        if (StringUtils.hasText(param.getCreateTimeStart())) {
            queryWrapper.ge(User::getCreateTime, param.getCreateTimeStart());
        }
        if (StringUtils.hasText(param.getCreateTimeEnd())) {
            queryWrapper.le(User::getCreateTime, param.getCreateTimeEnd());
        }

        // 按创建时间倒序排列
        queryWrapper.orderByDesc(User::getCreateTime);

        // 分页查询
        Page<User> page = new Page<>(pageNum, pageSize);
        IPage<User> userPage = this.page(page, queryWrapper);

        // 转换为结果对象
        Page<UserResult> resultPage = new Page<>(pageNum, pageSize);
        resultPage.setTotal(userPage.getTotal());
        resultPage.setPages(userPage.getPages());
        resultPage.setCurrent(userPage.getCurrent());
        resultPage.setSize(userPage.getSize());

        List<UserResult> userResults = UserConverter.toResultList(userPage.getRecords());
        resultPage.setRecords(userResults);

        return resultPage;
    }

    @Override
    public User getUserByUsername(String username) {
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getUsername, username);
        return this.getOne(queryWrapper);
    }

    @Override
    public Boolean existsByUsername(String username) {
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getUsername, username);
        return this.count(queryWrapper) > 0;
    }

    @Override
    public Boolean existsByEmail(String email) {
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getEmail, email);
        return this.count(queryWrapper) > 0;
    }

    @Override
    public Boolean existsByPhone(String phone) {
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getPhone, phone);
        return this.count(queryWrapper) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateUserStatus(UserStatusParam param) {
        User user = this.getById(param.getId());
        if (user == null) {
            throw new UserNotExistsException();
        }

        user.setStatus(param.getStatus());
        return this.updateById(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean resetPassword(UserRestPasswordParam param) {
        User user = this.getById(param.getId());
        if (user == null) {
            throw new UserNotExistsException();
        }

        // 加密新密码
        user.setPassword(passwordEncoder.encode(param.getPassword()));
        return this.updateById(user);
    }


    @Override
    public Long[] getUserRoles(Long userId) {
        LambdaQueryWrapper<UserRole> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserRole::getUserId, userId);
        List<UserRole> userRoles = userRoleMapper.selectList(queryWrapper);
        
        return userRoles.stream()
                .map(UserRole::getRoleId)
                .toArray(Long[]::new);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean removeUserRole(Long userId, Long roleId) {
        LambdaQueryWrapper<UserRole> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserRole::getUserId, userId);
        queryWrapper.eq(UserRole::getRoleId, roleId);
        
        return userRoleMapper.delete(queryWrapper) > 0;
    }

    /**
     * 为用户分配角色（私有方法）
     */
    private void assignRoles(Long userId, Long[] roleIds) {
        // 删除原有角色
        LambdaQueryWrapper<UserRole> deleteWrapper = new LambdaQueryWrapper<>();
        deleteWrapper.eq(UserRole::getUserId, userId);
        userRoleMapper.delete(deleteWrapper);
        
        // 添加新角色
        if (roleIds != null && roleIds.length > 0) {
            Arrays.stream(roleIds)
                    .map(roleId -> {
                        UserRole userRole = new UserRole();
                        userRole.setUserId(userId);
                        userRole.setRoleId(roleId);
                        return userRole;
                    })
                    .forEach(userRoleMapper::insert);
        }
    }

    @Override
    public List<String> getUserRoleCode(Long userId) {
        // 查询用户角色关联
        LambdaQueryWrapper<UserRole> userRoleWrapper = new LambdaQueryWrapper<>();
        userRoleWrapper.eq(UserRole::getUserId, userId);
        List<UserRole> userRoles = userRoleMapper.selectList(userRoleWrapper);

        if (userRoles.isEmpty()) {
            return List.of();
        }

        // 获取角色ID列表
        List<Long> roleIds = userRoles.stream()
                .map(UserRole::getRoleId)
                .collect(Collectors.toList());

        // 查询角色信息
        LambdaQueryWrapper<Role> roleWrapper = new LambdaQueryWrapper<>();
        roleWrapper.in(Role::getId, roleIds)
                .eq(Role::getStatus, 1); // 只查询启用状态的角色
        List<Role> roles = roleMapper.selectList(roleWrapper);

        return roles.stream()
                .map(Role::getRoleCode)
                .collect(Collectors.toList());
    }

    @Override
    public List<String> getUserPermissions(Long userId) {
        // 先获取用户角色
        List<String> roles = getUserRoleCode(userId);
        if (roles.isEmpty()) {
            return List.of();
        }

        // 根据角色编码查询角色ID
        LambdaQueryWrapper<Role> roleWrapper = new LambdaQueryWrapper<>();
        roleWrapper.in(Role::getRoleCode, roles)
                .eq(Role::getStatus, 1);
        List<Role> roleList = roleMapper.selectList(roleWrapper);

        if (roleList.isEmpty()) {
            return List.of();
        }

        List<Long> roleIds = roleList.stream()
                .map(Role::getId)
                .collect(Collectors.toList());

        // 查询角色权限关联
        LambdaQueryWrapper<RolePermission> rolePermissionWrapper = new LambdaQueryWrapper<>();
        rolePermissionWrapper.in(RolePermission::getRoleId, roleIds);
        List<RolePermission> rolePermissions = rolePermissionMapper.selectList(rolePermissionWrapper);

        if (rolePermissions.isEmpty()) {
            return List.of();
        }

        // 获取权限ID列表
        List<Long> permissionIds = rolePermissions.stream()
                .map(RolePermission::getPermissionId)
                .distinct()
                .collect(Collectors.toList());

        // 查询权限信息获取权限编码
        LambdaQueryWrapper<Permission> permissionWrapper = new LambdaQueryWrapper<>();
        permissionWrapper.in(Permission::getId, permissionIds);
        List<Permission> permissions = permissionMapper.selectList(permissionWrapper);

        return permissions.stream()
                .map(Permission::getPermCode)
                .collect(Collectors.toList());
    }
}
