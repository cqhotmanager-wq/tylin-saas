package com.tylin.saas.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.tylin.common.constant.HttpStatus;
import com.tylin.common.context.ApplicationContextHolder;
import com.tylin.common.exception.ServiceException;
import com.tylin.saas.system.domain.converter.PermissionConverter;
import com.tylin.saas.system.domain.entity.Permission;
import com.tylin.saas.system.domain.param.permission.PermissionCreateParam;
import com.tylin.saas.system.domain.param.permission.PermissionQueryParam;
import com.tylin.saas.system.domain.param.permission.PermissionUpdateParam;
import com.tylin.saas.system.domain.result.permission.PermissionDetailResult;
import com.tylin.saas.system.domain.result.permission.PermissionResult;
import com.tylin.saas.system.mapper.PermissionMapper;
import com.tylin.saas.system.service.PermissionService;
import com.tylin.saas.system.service.UserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * <p>
 * 系统权限表 服务实现类
 * </p>
 *
 * @author reagan
 * @since 2025-09-12
 */
@Service
public class PermissionServiceImpl extends ServiceImpl<PermissionMapper, Permission> implements PermissionService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createPermission(PermissionCreateParam param) {
        // 检查权限编码是否已存在
        if (existsByPermCode(param.getPermCode())) {
            throw new ServiceException("权限编码已存在", HttpStatus.ERROR);
        }
        
        // 检查权限名称是否已存在
        if (existsByPermName(param.getPermName())) {
            throw new ServiceException("权限名称已存在", HttpStatus.ERROR);
        }
        
        // 创建权限
        Permission permission = PermissionConverter.toEntity(param);
        
        this.save(permission);
        
        return permission.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updatePermission(PermissionUpdateParam param) {
        // 检查权限是否存在
        Permission existPermission = this.getById(param.getId());
        if (existPermission == null) {
            throw new ServiceException("权限不存在", HttpStatus.ERROR);
        }
        
        // 检查权限编码是否被其他权限使用
        if (StringUtils.hasText(param.getPermCode()) && !param.getPermCode().equals(existPermission.getPermCode())) {
            if (existsByPermCode(param.getPermCode())) {
                throw new ServiceException("权限编码已存在", HttpStatus.ERROR);
            }
        }
        
        // 检查权限名称是否被其他权限使用
        if (StringUtils.hasText(param.getPermName()) && !param.getPermName().equals(existPermission.getPermName())) {
            if (existsByPermName(param.getPermName())) {
                throw new ServiceException("权限名称已存在", HttpStatus.ERROR);
            }
        }
        
        // 更新权限
        Permission permission = PermissionConverter.toEntity(param);
        
        return this.updateById(permission);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean deletePermission(Long id) {
        // 检查权限是否存在
        Permission permission = this.getById(id);
        if (permission == null) {
            throw new ServiceException("权限不存在", HttpStatus.ERROR);
        }
        
        // 检查是否有子权限
        List<PermissionResult> children = getPermissionsByParentId(id);
        if (!children.isEmpty()) {
            throw new ServiceException("该权限下还有子权限，无法删除", HttpStatus.ERROR);
        }
        
        // 删除权限
        return this.removeById(id);
    }

    @Override
    public PermissionDetailResult getPermissionDetail(Long id) {
        Permission permission = this.getById(id);
        if (permission == null) {
            throw new ServiceException("权限不存在", HttpStatus.ERROR);
        }
        
        PermissionDetailResult result = PermissionConverter.toDetailResult(permission);
        
        // 获取子权限
        List<PermissionResult> children = getPermissionsByParentId(id);
        result.setChildren(children);
        
        // 获取父权限名称
        if (permission.getParentId() != null && permission.getParentId() > 0) {
            Permission parent = this.getById(permission.getParentId());
            if (parent != null) {
                result.setParentName(parent.getPermName());
            }
        }
        
        return result;
    }

    @Override
    public IPage<PermissionResult> getPermissionPage(PermissionQueryParam param, Integer pageNum, Integer pageSize) {
        // 构建查询条件
        LambdaQueryWrapper<Permission> queryWrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(param.getPermCode())) {
            queryWrapper.like(Permission::getPermCode, param.getPermCode());
        }
        if (StringUtils.hasText(param.getPermName())) {
            queryWrapper.like(Permission::getPermName, param.getPermName());
        }
        if (StringUtils.hasText(param.getModule())) {
            queryWrapper.like(Permission::getModule, param.getModule());
        }
        if (param.getType() != null) {
            queryWrapper.eq(Permission::getType, param.getType());
        }
        if (param.getParentId() != null) {
            queryWrapper.eq(Permission::getParentId, param.getParentId());
        }
        if (StringUtils.hasText(param.getCreateTimeStart())) {
            queryWrapper.ge(Permission::getCreateTime, param.getCreateTimeStart());
        }
        if (StringUtils.hasText(param.getCreateTimeEnd())) {
            queryWrapper.le(Permission::getCreateTime, param.getCreateTimeEnd());
        }
        
        // 按排序号和创建时间排序
        queryWrapper.orderByAsc(Permission::getSort).orderByDesc(Permission::getCreateTime);
        
        // 分页查询
        Page<Permission> page = new Page<>(pageNum, pageSize);
        IPage<Permission> permissionPage = this.page(page, queryWrapper);
        
        // 转换为结果对象
        Page<PermissionResult> resultPage = new Page<>(pageNum, pageSize);
        resultPage.setTotal(permissionPage.getTotal());
        resultPage.setPages(permissionPage.getPages());
        resultPage.setCurrent(permissionPage.getCurrent());
        resultPage.setSize(permissionPage.getSize());
        
        List<PermissionResult> permissionResults = PermissionConverter.toResultList(permissionPage.getRecords());
        
        resultPage.setRecords(permissionResults);
        
        return resultPage;
    }

    @Override
    public Permission getPermissionByCode(String permCode) {
        LambdaQueryWrapper<Permission> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Permission::getPermCode, permCode);
        return this.getOne(queryWrapper);
    }

    @Override
    public Boolean existsByPermCode(String permCode) {
        LambdaQueryWrapper<Permission> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Permission::getPermCode, permCode);
        return this.count(queryWrapper) > 0;
    }

    @Override
    public Boolean existsByPermName(String permName) {
        LambdaQueryWrapper<Permission> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Permission::getPermName, permName);
        return this.count(queryWrapper) > 0;
    }

    @Override
    public List<PermissionResult> getPermissionTree() {
        // 获取所有权限
        List<Permission> allPermissions = this.list();
        
        // 转换为结果对象
        List<PermissionResult> allResults = PermissionConverter.toResultList(allPermissions);
        
        // 构建树形结构
        return buildPermissionTree(allResults, null);
    }

    @Override
    public List<PermissionResult> getPermissionsByParentId(Long parentId) {
        LambdaQueryWrapper<Permission> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Permission::getParentId, parentId);
        queryWrapper.orderByAsc(Permission::getSort);
        
        List<Permission> permissions = this.list(queryWrapper);
        
        return PermissionConverter.toResultList(permissions);
    }

    @Override
    public List<PermissionResult> getPermissionsByModule(String module) {
        LambdaQueryWrapper<Permission> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Permission::getModule, module);
        queryWrapper.orderByAsc(Permission::getSort);
        
        List<Permission> permissions = this.list(queryWrapper);
        
        return PermissionConverter.toResultList(permissions);
    }

    @Override
    public List<PermissionResult> getPermissionsByType(Integer type) {
        LambdaQueryWrapper<Permission> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Permission::getType, type);
        queryWrapper.orderByAsc(Permission::getSort);
        
        List<Permission> permissions = this.list(queryWrapper);
        
        return PermissionConverter.toResultList(permissions);
    }

    @Override
    public List<PermissionResult> getUserMenuPermissions(Long userId) {
        // 先获取用户的所有权限编码
        UserService userService = ApplicationContextHolder.getBean(UserService.class);
        List<String> userPermissions = userService.getUserPermissions(userId);
        
        if (userPermissions.isEmpty()) {
            return List.of();
        }
        
        // 根据权限编码查询权限信息，只查询菜单类型的权限
        LambdaQueryWrapper<Permission> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(Permission::getPermCode, userPermissions)
                .eq(Permission::getType, 1) // 1表示菜单类型
                .orderByAsc(Permission::getSort);
        
        List<Permission> permissions = this.list(queryWrapper);
        
        // 转换为结果对象
        List<PermissionResult> allResults = PermissionConverter.toResultList(permissions);
        
        // 构建树形结构
        return buildPermissionTree(allResults, null);
    }

    /**
     * 构建权限树
     */
    private List<PermissionResult> buildPermissionTree(List<PermissionResult> allPermissions, Long parentId) {
        return allPermissions.stream()
                .filter(permission -> {
                    // 根节点：parentId为0或null时，查找parentId为0或null的权限
                    if (parentId == null || parentId == 0) {
                        return permission.getParentId() == null || permission.getParentId() == 0;
                    }
                    // 子节点：parentId不为0时，查找parentId等于当前parentId的权限
                    return parentId.equals(permission.getParentId());
                })
                .peek(permission -> {
                    List<PermissionResult> children = buildPermissionTree(allPermissions, permission.getId());
                    permission.setChildren(children);
                })
                .collect(Collectors.toList());
    }
}
