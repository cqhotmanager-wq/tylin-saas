package com.tylin.saas.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.tylin.common.constant.HttpStatus;
import com.tylin.common.exception.ServiceException;
import com.tylin.saas.system.domain.converter.RoleConverter;
import com.tylin.saas.system.domain.entity.Role;
import com.tylin.saas.system.domain.entity.RolePermission;
import com.tylin.saas.system.domain.param.role.RoleCreateParam;
import com.tylin.saas.system.domain.param.role.RoleQueryParam;
import com.tylin.saas.system.domain.param.role.RoleStatusParam;
import com.tylin.saas.system.domain.param.role.RoleUpdateParam;
import com.tylin.saas.system.domain.result.role.RoleDetailResult;
import com.tylin.saas.system.domain.result.role.RoleResult;
import com.tylin.saas.system.mapper.RoleMapper;
import com.tylin.saas.system.mapper.RolePermissionMapper;
import com.tylin.saas.system.service.RoleService;
import jakarta.annotation.Resource;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * <p>
 * 系统角色表 服务实现类
 * </p>
 *
 * @author reagan
 * @since 2025-09-12
 */
@Service
public class RoleServiceImpl extends ServiceImpl<RoleMapper, Role> implements RoleService {

    @Resource
    private RolePermissionMapper rolePermissionMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createRole(RoleCreateParam param) {
        // 检查角色编码是否已存在
        if (existsByRoleCode(param.getRoleCode())) {
            throw new ServiceException("角色编码已存在", HttpStatus.ERROR);
        }
        
        // 检查角色名称是否已存在
        if (existsByRoleName(param.getRoleName())) {
            throw new ServiceException("角色名称已存在", HttpStatus.ERROR);
        }
        
        // 创建角色
        Role role = RoleConverter.toEntity(param);
        role.setCreatedBy(this.getCurrentUser());
        this.save(role);
        
        // 分配权限
        if (param.getPermissionIds() != null && param.getPermissionIds().length > 0) {
            assignPermissions(role.getId(), param.getPermissionIds());
        }
        
        return role.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateRole(RoleUpdateParam param) {
        // 检查角色是否存在
        Role existRole = this.getById(param.getId());
        if (existRole == null) {
            throw new ServiceException("角色不存在", HttpStatus.ERROR);
        }
        
        // 检查角色编码是否被其他角色使用
        if (StringUtils.hasText(param.getRoleCode()) && !param.getRoleCode().equals(existRole.getRoleCode())) {
            if (existsByRoleCode(param.getRoleCode())) {
                throw new ServiceException("角色编码已存在", HttpStatus.ERROR);
            }
        }
        
        // 检查角色名称是否被其他角色使用
        if (StringUtils.hasText(param.getRoleName()) && !param.getRoleName().equals(existRole.getRoleName())) {
            if (existsByRoleName(param.getRoleName())) {
                throw new ServiceException("角色名称已存在", HttpStatus.ERROR);
            }
        }
        
        // 更新角色
        Role role = RoleConverter.toEntity(param);
        
        Boolean result = this.updateById(role);
        
        // 更新权限
        if (param.getPermissionIds() != null) {
            assignPermissions(param.getId(), param.getPermissionIds());
        }
        
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean deleteRole(Long id) {
        // 检查角色是否存在
        Role role = this.getById(id);
        if (role == null) {
            throw new ServiceException("角色不存在", HttpStatus.ERROR);
        }
        
        // 删除角色权限关联
        LambdaQueryWrapper<RolePermission> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RolePermission::getRoleId, id);
        rolePermissionMapper.delete(wrapper);
        
        // 删除角色
        return this.removeById(id);
    }

    @Override
    public RoleDetailResult getRoleDetail(Long id) {
        Role role = this.getById(id);
        if (role == null) {
            throw new ServiceException("角色不存在", HttpStatus.ERROR);
        }
        
        RoleDetailResult result = RoleConverter.toDetailResult(role);
        
        // 获取权限列表
        Long[] permissionIds = getRolePermissions(id);
        result.setUserCount(permissionIds.length); // 临时使用权限数量作为用户数量
        
        return result;
    }

    @Override
    public IPage<RoleResult> getRolePage(RoleQueryParam param, Integer pageNum, Integer pageSize) {
        // 构建查询条件
        LambdaQueryWrapper<Role> queryWrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(param.getRoleCode())) {
            queryWrapper.like(Role::getRoleCode, param.getRoleCode());
        }
        if (StringUtils.hasText(param.getRoleName())) {
            queryWrapper.like(Role::getRoleName, param.getRoleName());
        }
        if (param.getStatus() != null) {
            queryWrapper.eq(Role::getStatus, param.getStatus());
        }
        if (StringUtils.hasText(param.getCreatedAtStart())) {
            queryWrapper.ge(Role::getCreatedAt, param.getCreatedAtStart());
        }
        if (StringUtils.hasText(param.getCreatedAtEnd())) {
            queryWrapper.le(Role::getCreatedAt, param.getCreatedAtEnd());
        }
        
        // 按创建时间倒序排列
        queryWrapper.orderByDesc(Role::getCreatedAt);
        
        // 分页查询 - 使用 MyBatis-Plus 的 page 方法
        Page<Role> page = new Page<>(pageNum, pageSize);
        IPage<Role> rolePage = this.page(page, queryWrapper);
        
        // 转换为结果对象
        Page<RoleResult> resultPage = new Page<>(pageNum, pageSize);
        resultPage.setTotal(rolePage.getTotal());
        resultPage.setCurrent(rolePage.getCurrent());
        resultPage.setSize(rolePage.getSize());
        
        List<RoleResult> roleResults = RoleConverter.toResultList(rolePage.getRecords());
        
        resultPage.setRecords(roleResults);
        
        return resultPage;
    }

    @Override
    public Role getRoleByCode(String roleCode) {
        LambdaQueryWrapper<Role> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Role::getRoleCode, roleCode);
        return this.getOne(queryWrapper);
    }

    @Override
    public Boolean existsByRoleCode(String roleCode) {
        LambdaQueryWrapper<Role> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Role::getRoleCode, roleCode);
        return this.count(queryWrapper) > 0;
    }

    @Override
    public Boolean existsByRoleName(String roleName) {
        LambdaQueryWrapper<Role> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Role::getRoleName, roleName);
        return this.count(queryWrapper) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateRoleStatus(RoleStatusParam param) {
        Role role = this.getById(param.getId());
        if (role == null) {
            throw new ServiceException("角色不存在", HttpStatus.ERROR);
        }
        
        role.setStatus(param.getStatus());
        return this.updateById(role);
    }


    @Override
    public Long[] getRolePermissions(Long roleId) {
        LambdaQueryWrapper<RolePermission> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(RolePermission::getRoleId, roleId);
        List<RolePermission> rolePermissions = rolePermissionMapper.selectList(queryWrapper);
        
        return rolePermissions.stream()
                .map(RolePermission::getPermissionId)
                .toArray(Long[]::new);
    }

    /**
     * 为角色分配权限（私有方法）
     */
    private void assignPermissions(Long roleId, Long[] permissionIds) {
        // 删除原有权限
        LambdaQueryWrapper<RolePermission> deleteWrapper = new LambdaQueryWrapper<>();
        deleteWrapper.eq(RolePermission::getRoleId, roleId);
        rolePermissionMapper.delete(deleteWrapper);
        
        // 添加新权限
        if (permissionIds != null && permissionIds.length > 0) {
            Arrays.stream(permissionIds)
                    .map(permissionId -> {
                        RolePermission rolePermission = new RolePermission();
                        rolePermission.setRoleId(roleId);
                        rolePermission.setPermissionId(permissionId);
                        return rolePermission;
                    })
                    .forEach(rolePermissionMapper::insert);
        }
    }
}
