package com.tylin.saas.system.domain.converter;

import cn.hutool.core.bean.BeanUtil;
import com.tylin.saas.system.domain.entity.Permission;
import com.tylin.saas.system.domain.param.permission.PermissionCreateParam;
import com.tylin.saas.system.domain.param.permission.PermissionUpdateParam;
import com.tylin.saas.system.domain.result.permission.PermissionDetailResult;
import com.tylin.saas.system.domain.result.permission.PermissionResult;
import com.tylin.saas.system.domain.result.permission.PermissionSimpleResult;

import java.util.List;
import java.util.stream.Collectors;

public class PermissionConverter {

    // Param -> Entity
    public static Permission toEntity(PermissionCreateParam param) {
        if (param == null) {
            return null;
        }
        Permission permission = new Permission();
        BeanUtil.copyProperties(param, permission);
        return permission;
    }
    
    public static Permission toEntity(PermissionUpdateParam param) {
        if (param == null) {
            return null;
        }
        Permission permission = new Permission();
        BeanUtil.copyProperties(param, permission);
        return permission;
    }

    // Entity -> Result
    public static PermissionResult toResult(Permission permission) {
        if (permission == null) {
            return null;
        }
        PermissionResult result = new PermissionResult();
        BeanUtil.copyProperties(permission, result);
        return result;
    }
    
    public static PermissionSimpleResult toSimpleResult(Permission permission) {
        if (permission == null) {
            return null;
        }
        PermissionSimpleResult result = new PermissionSimpleResult();
        BeanUtil.copyProperties(permission, result);
        return result;
    }
    
    public static PermissionDetailResult toDetailResult(Permission permission) {
        if (permission == null) {
            return null;
        }
        PermissionDetailResult result = new PermissionDetailResult();
        BeanUtil.copyProperties(permission, result);
        return result;
    }

    // List转换
    public static List<PermissionResult> toResultList(List<Permission> permissions) {
        if (permissions == null) {
            return null;
        }
        return permissions.stream()
                .map(PermissionConverter::toResult)
                .collect(Collectors.toList());
    }
    


}
