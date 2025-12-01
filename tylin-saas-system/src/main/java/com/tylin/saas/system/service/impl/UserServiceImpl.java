package com.tylin.saas.system.service.impl;

import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.spring.service.impl.ServiceImpl;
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
import jakarta.annotation.Resource;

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

    @Resource
    private UserRoleMapper userRoleMapper;

    @Resource
    private RoleMapper roleMapper;

    @Resource
    private RolePermissionMapper rolePermissionMapper;

    @Resource
    private PermissionMapper permissionMapper;

    @Resource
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
        user.setDeleted(0);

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
    public Page<UserResult> getUserPage(UserQueryParam param, Integer pageNum, Integer pageSize) {
        // 构建查询条件 - 使用 MyBatis-Flex 的 QueryWrapper API
        QueryWrapper queryWrapper = QueryWrapper.create();

        if (StringUtils.hasText(param.getUsername())) {
            queryWrapper.where(User::getUsername).like(param.getUsername());
        }
        if (StringUtils.hasText(param.getRealName())) {
            queryWrapper.and(User::getRealName).like(param.getRealName());
        }
        if (StringUtils.hasText(param.getEmail())) {
            queryWrapper.and(User::getEmail).like(param.getEmail());
        }
        if (StringUtils.hasText(param.getPhone())) {
            queryWrapper.and(User::getPhone).like(param.getPhone());
        }
        if (param.getStatus() != null) {
            queryWrapper.and(User::getStatus).eq(param.getStatus());
        }
        if (StringUtils.hasText(param.getCreatedAtStart())) {
            queryWrapper.and(User::getCreatedAt).ge(param.getCreatedAtStart());
        }
        if (StringUtils.hasText(param.getCreatedAtEnd())) {
            queryWrapper.and(User::getCreatedAt).le(param.getCreatedAtEnd());
        }

        // 按创建时间倒序排列
        queryWrapper.orderBy(User::getCreatedAt, false);

        // 分页查询 - 使用 MyBatis-Flex 的 page 方法
        Page<User> page = new Page<>(pageNum, pageSize);
        Page<User> userPage = this.page(page, queryWrapper);

        // 转换为结果对象
        Page<UserResult> resultPage = new Page<>(pageNum, pageSize);
        resultPage.setTotalRow(userPage.getTotalRow());
        resultPage.setPageNumber(userPage.getPageNumber());
        resultPage.setPageSize(userPage.getPageSize());

        List<UserResult> userResults = UserConverter.toResultList(userPage.getRecords());
        resultPage.setRecords(userResults);

        return resultPage;
    }

    @Override
    public User getUserByUsername(String username) {
        QueryWrapper queryWrapper = QueryWrapper.create();
        queryWrapper.where(User::getUsername).eq(username);
        return this.getOne(queryWrapper);
    }

    @Override
    public Boolean existsByUsername(String username) {
        QueryWrapper queryWrapper = QueryWrapper.create();
        queryWrapper.where(User::getUsername).eq(username);
        return this.count(queryWrapper) > 0;
    }

    @Override
    public Boolean existsByEmail(String email) {
        QueryWrapper queryWrapper = QueryWrapper.create();
        queryWrapper.where(User::getEmail).eq(email);
        return this.count(queryWrapper) > 0;
    }

    @Override
    public Boolean existsByPhone(String phone) {
        QueryWrapper queryWrapper = QueryWrapper.create();
        queryWrapper.where(User::getPhone).eq(phone);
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
        QueryWrapper queryWrapper = QueryWrapper.create();
        queryWrapper.where(UserRole::getUserId).eq(userId);
        List<UserRole> userRoles = userRoleMapper.selectListByQuery(queryWrapper);
        
        return userRoles.stream()
                .map(UserRole::getRoleId)
                .toArray(Long[]::new);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean removeUserRole(Long userId, Long roleId) {
        QueryWrapper queryWrapper = QueryWrapper.create();
        queryWrapper.where(UserRole::getUserId).eq(userId)
                   .and(UserRole::getRoleId).eq(roleId);
        
        return userRoleMapper.deleteByQuery(queryWrapper) > 0;
    }

    /**
     * 为用户分配角色（私有方法）
     */
    private void assignRoles(Long userId, Long[] roleIds) {
        // 删除原有角色
        QueryWrapper deleteWrapper = QueryWrapper.create();
        deleteWrapper.where(UserRole::getUserId).eq(userId);
        userRoleMapper.deleteByQuery(deleteWrapper);
        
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
        QueryWrapper userRoleWrapper = QueryWrapper.create();
        userRoleWrapper.where(UserRole::getUserId).eq(userId);
        List<UserRole> userRoles = userRoleMapper.selectListByQuery(userRoleWrapper);

        if (userRoles.isEmpty()) {
            return List.of();
        }

        // 获取角色ID列表
        List<Long> roleIds = userRoles.stream()
                .map(UserRole::getRoleId)
                .collect(Collectors.toList());

        // 查询角色信息
        QueryWrapper roleWrapper = QueryWrapper.create();
        roleWrapper.where(Role::getId).in(roleIds)
                .and(Role::getStatus).eq(1); // 只查询启用状态的角色
        List<Role> roles = roleMapper.selectListByQuery(roleWrapper);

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
        QueryWrapper roleWrapper = QueryWrapper.create();
        roleWrapper.where(Role::getRoleCode).in(roles)
                .and(Role::getStatus).eq(1);
        List<Role> roleList = roleMapper.selectListByQuery(roleWrapper);

        if (roleList.isEmpty()) {
            return List.of();
        }

        List<Long> roleIds = roleList.stream()
                .map(Role::getId)
                .collect(Collectors.toList());

        // 查询角色权限关联
        QueryWrapper rolePermissionWrapper = QueryWrapper.create();
        rolePermissionWrapper.where(RolePermission::getRoleId).in(roleIds);
        List<RolePermission> rolePermissions = rolePermissionMapper.selectListByQuery(rolePermissionWrapper);

        if (rolePermissions.isEmpty()) {
            return List.of();
        }

        // 获取权限ID列表
        List<Long> permissionIds = rolePermissions.stream()
                .map(RolePermission::getPermissionId)
                .distinct()
                .collect(Collectors.toList());

        // 查询权限信息获取权限编码
        QueryWrapper permissionWrapper = QueryWrapper.create();
        permissionWrapper.where(Permission::getId).in(permissionIds);
        List<Permission> permissions = permissionMapper.selectListByQuery(permissionWrapper);

        return permissions.stream()
                .map(Permission::getPermCode)
                .collect(Collectors.toList());
    }
}
