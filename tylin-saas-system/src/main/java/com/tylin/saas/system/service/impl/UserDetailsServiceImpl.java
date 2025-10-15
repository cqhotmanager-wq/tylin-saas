package com.tylin.saas.system.service.impl;

import com.tylin.common.context.ApplicationContextHolder;
import com.tylin.saas.system.domain.entity.User;
import com.tylin.saas.system.domain.security.CustomUserDetails;

import com.tylin.saas.system.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Spring Security 用户详情服务实现
 */

@Service
@Slf4j
public class UserDetailsServiceImpl implements UserDetailsService {


    @Autowired
    private ApplicationContextHolder applicationContextHolder;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        log.info("loadUserByUsername username:{}", username);
        UserService userService = applicationContextHolder.getBean(UserService.class);
        // 根据用户名查询用户
        User user = userService.getUserByUsername(username);
        if (user == null) {
            throw new UsernameNotFoundException("用户不存在: " + username);
        }

        // 检查用户状态
        if (user.getStatus() == 0) {
            throw new UsernameNotFoundException("用户已被禁用: " + username);
        }

        // 获取用户角色
        List<String> roles = userService.getUserRoleCode(user.getId());
        
        // 获取用户权限
        List<String> permissions = userService.getUserPermissions(user.getId());

        // 创建自定义用户详情
        return new CustomUserDetails(user, roles, permissions);
    }
}
