package com.tylin.saas.system.controller;

import com.tylin.common.constant.HttpStatus;
import com.tylin.common.response.ApiResponse;
import com.tylin.saas.system.domain.entity.User;
import com.tylin.saas.system.domain.result.index.UserInfoResult;
import com.tylin.saas.system.domain.result.permission.PermissionResult;
import com.tylin.saas.system.service.PermissionService;
import com.tylin.saas.system.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * <p>
 * 首页控制器 - 用户登录成功后的首页信息
 * </p>
 *
 * @author reagan
 * @since 2025-01-27
 */
@Tag(name = "首页", description = "用户登录成功后的首页相关接口")
@RestController
@RequestMapping("/index")
@Slf4j
public class IndexController {

    @Autowired
    private PermissionService permissionService;
    
    @Autowired
    private UserService userService;

    @Operation(summary = "获取用户信息和菜单权限", description = "用户登录成功后获取用户基本信息和菜单权限树")
    @GetMapping("/load")
    public ApiResponse<UserInfoResult> load() {
        try {
            // 从SecurityContextHolder中获取用户信息
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null || !authentication.isAuthenticated()) {
                return ApiResponse.error(HttpStatus.UNAUTHORIZED, "用户未登录");
            }

            // 获取用户名
            String username = authentication.getName();
            log.info("当前登录用户名: {}", username);
            
            // 通过用户名获取用户信息
            User user = userService.getUserByUsername(username);
            if (user == null) {
                return ApiResponse.error(HttpStatus.UNAUTHORIZED, "用户不存在: " + username);
            }
            
            // 检查用户状态
            if (user.getStatus() == 0) {
                return ApiResponse.error(HttpStatus.UNAUTHORIZED, "用户已被禁用: " + username);
            }
            
            // 获取用户角色
            List<String> roles = userService.getUserRoleCode(user.getId());
            
            // 获取用户权限
            List<String> permissions = userService.getUserPermissions(user.getId());
            
            // 构建用户信息
            UserInfoResult userInfo = new UserInfoResult();
            userInfo.setId(user.getId());
            userInfo.setUsername(user.getUsername());
            userInfo.setRealName(user.getRealName());
            userInfo.setEmail(user.getEmail());
            userInfo.setPhone(user.getPhone());
            userInfo.setRoles(roles);
            userInfo.setPermissions(permissions);
            
            // 获取用户菜单权限树
            List<PermissionResult> menuPermissions = permissionService.getUserMenuPermissions(user.getId());
            userInfo.setMenuPermissions(menuPermissions);
            
            log.info("用户 {} 获取首页信息成功", username);
            
            return ApiResponse.success(userInfo);
            
        } catch (Exception e) {
            log.error("获取用户信息失败", e);
            return ApiResponse.error(HttpStatus.ERROR, "获取用户信息失败: " + e.getMessage());
        }
    }

}
