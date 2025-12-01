package com.tylin.saas.system.service.impl;

import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.spring.service.impl.ServiceImpl;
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
    public Page<PermissionResult> getPermissionPage(PermissionQueryParam param, Integer pageNum, Integer pageSize) {
        // 构建查询条件
        QueryWrapper queryWrapper = QueryWrapper.create();
        
        if (StringUtils.hasText(param.getPermCode())) {
            queryWrapper.where(Permission::getPermCode).like(param.getPermCode());
        }
        if (StringUtils.hasText(param.getPermName())) {
            queryWrapper.and(Permission::getPermName).like(param.getPermName());
        }
        if (StringUtils.hasText(param.getModule())) {
            queryWrapper.and(Permission::getModule).like(param.getModule());
        }
        if (param.getType() != null) {
            queryWrapper.and(Permission::getType).eq(param.getType());
        }
        if (param.getParentId() != null) {
            queryWrapper.and(Permission::getParentId).eq(param.getParentId());
        }
        if (StringUtils.hasText(param.getCreatedAtStart())) {
            queryWrapper.and(Permission::getCreatedAt).ge(param.getCreatedAtStart());
        }
        if (StringUtils.hasText(param.getCreatedAtEnd())) {
            queryWrapper.and(Permission::getCreatedAt).le(param.getCreatedAtEnd());
        }
        
        // 按排序号和创建时间排序
        queryWrapper.orderBy(Permission::getSort, true).orderBy(Permission::getCreatedAt, false);
        
        // 分页查询 - 使用 MyBatis-Flex 的 page 方法
        Page<Permission> page = new Page<>(pageNum, pageSize);
        Page<Permission> permissionPage = this.page(page, queryWrapper);
        
        // 转换为结果对象
        Page<PermissionResult> resultPage = new Page<>(pageNum, pageSize);
        resultPage.setTotalRow(permissionPage.getTotalRow());
        resultPage.setPageNumber(permissionPage.getPageNumber());
        resultPage.setPageSize(permissionPage.getPageSize());
        
        List<PermissionResult> permissionResults = PermissionConverter.toResultList(permissionPage.getRecords());
        
        resultPage.setRecords(permissionResults);
        
        return resultPage;
    }

    @Override
    public Permission getPermissionByCode(String permCode) {
        QueryWrapper queryWrapper = QueryWrapper.create();
        queryWrapper.where(Permission::getPermCode).eq(permCode);
        return this.getOne(queryWrapper);
    }

    @Override
    public Boolean existsByPermCode(String permCode) {
        QueryWrapper queryWrapper = QueryWrapper.create();
        queryWrapper.where(Permission::getPermCode).eq(permCode);
        return this.count(queryWrapper) > 0;
    }

    @Override
    public Boolean existsByPermName(String permName) {
        QueryWrapper queryWrapper = QueryWrapper.create();
        queryWrapper.where(Permission::getPermName).eq(permName);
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
        QueryWrapper queryWrapper = QueryWrapper.create();
        queryWrapper.where(Permission::getParentId).eq(parentId);
        queryWrapper.orderBy(Permission::getSort, true);
        
        List<Permission> permissions = this.list(queryWrapper);
        
        return PermissionConverter.toResultList(permissions);
    }

    @Override
    public List<PermissionResult> getPermissionsByModule(String module) {
        QueryWrapper queryWrapper = QueryWrapper.create();
        queryWrapper.where(Permission::getModule).eq(module);
        queryWrapper.orderBy(Permission::getSort, true);
        
        List<Permission> permissions = this.list(queryWrapper);
        
        return PermissionConverter.toResultList(permissions);
    }

    @Override
    public List<PermissionResult> getPermissionsByType(Integer type) {
        QueryWrapper queryWrapper = QueryWrapper.create();
        queryWrapper.where(Permission::getType).eq(type);
        queryWrapper.orderBy(Permission::getSort, true);
        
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
        QueryWrapper queryWrapper = QueryWrapper.create();
        queryWrapper.where(Permission::getPermCode).in(userPermissions)
                .and(Permission::getType).eq(1) // 1表示菜单类型
                .orderBy(Permission::getSort, true);
        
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
