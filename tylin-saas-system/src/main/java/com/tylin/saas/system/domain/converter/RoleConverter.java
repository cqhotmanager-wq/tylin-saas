package com.tylin.saas.system.domain.converter;

import cn.hutool.core.bean.BeanUtil;
import com.tylin.saas.system.domain.entity.Role;
import com.tylin.saas.system.domain.param.role.RoleCreateParam;
import com.tylin.saas.system.domain.param.role.RoleUpdateParam;
import com.tylin.saas.system.domain.result.role.RoleDetailResult;
import com.tylin.saas.system.domain.result.role.RoleResult;
import com.tylin.saas.system.domain.result.role.RoleSimpleResult;

import java.util.List;
import java.util.stream.Collectors;

public class RoleConverter {

    // Param -> Entity
    public static Role toEntity(RoleCreateParam param) {
        if (param == null) {
            return null;
        }
        Role role = new Role();
        BeanUtil.copyProperties(param, role);
        return role;
    }
    
    public static Role toEntity(RoleUpdateParam param) {
        if (param == null) {
            return null;
        }
        Role role = new Role();
        BeanUtil.copyProperties(param, role);
        return role;
    }

    // Entity -> Result
    public static RoleResult toResult(Role role) {
        if (role == null) {
            return null;
        }
        RoleResult result = new RoleResult();
        BeanUtil.copyProperties(role, result);
        return result;
    }
    
    public static RoleSimpleResult toSimpleResult(Role role) {
        if (role == null) {
            return null;
        }
        RoleSimpleResult result = new RoleSimpleResult();
        BeanUtil.copyProperties(role, result);
        return result;
    }
    
    public static RoleDetailResult toDetailResult(Role role) {
        if (role == null) {
            return null;
        }
        RoleDetailResult result = new RoleDetailResult();
        BeanUtil.copyProperties(role, result);
        return result;
    }

    // List转换
    public static List<RoleResult> toResultList(List<Role> roles) {
        if (roles == null) {
            return null;
        }
        return roles.stream()
                .map(RoleConverter::toResult)
                .collect(Collectors.toList());
    }
    

}
