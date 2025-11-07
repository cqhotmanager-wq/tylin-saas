package com.tylin.saas.system.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.tylin.common.constant.HttpStatus;
import com.tylin.common.response.ApiResponse;
import com.tylin.request.annotation.DuplicateSubmit;
import com.tylin.saas.sdk.log.annotation.OperationLog;
import com.tylin.saas.system.domain.param.user.*;

import com.tylin.saas.system.domain.result.user.UserDetailResult;
import com.tylin.saas.system.domain.result.user.UserResult;
import com.tylin.saas.system.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;

/**
 * <p>
 * 系统用户表 前端控制器
 * </p>
 *
 * @author reagan
 * @since 2025-09-12
 */
@Tag(name = "用户管理", description = "用户相关接口")
@RestController
@RequestMapping("/user")
@Validated
public class UserController {

    @Autowired
    private UserService userService;

    @Operation(summary = "创建用户", description = "创建新用户")
    @PostMapping("/create")
    @DuplicateSubmit(
            expireTime = 3,              // 3秒内不允许重复提交
            message = "操作过于频繁，请稍后重试",
            includeUserInfo = false       // 不包含用户信息
    )
    @PreAuthorize("hasAuthority('user:add')")
    @OperationLog(module = "用户管理", operation = "创建用户", description = "创建新用户")
    public ApiResponse<Long> createUser(@Valid @RequestBody UserCreateParam param) {
        try {
            Long userId = userService.createUser(param);
            return ApiResponse.success(userId);
        } catch (Exception e) {
            return ApiResponse.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Operation(summary = "更新用户", description = "更新用户信息")
    @PostMapping("/update")
    @DuplicateSubmit(
            expireTime = 3,              // 3秒内不允许重复提交
            message = "操作过于频繁，请稍后重试",
            includeUserInfo = false       // 不包含用户信息
    )
    @PreAuthorize("hasAuthority('user:edit')")
    @OperationLog(module = "用户管理", operation = "更新用户", description = "更新用户信息")
    public ApiResponse<Boolean> updateUser(@Valid @RequestBody UserUpdateParam param) {
        try {
            Boolean result = userService.updateUser(param);
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Operation(summary = "删除用户", description = "根据ID删除用户")
    @GetMapping("/delete/{id}")
    @PreAuthorize("hasAuthority('user:delete')")
    @OperationLog(module = "用户管理", operation = "删除用户", description = "根据ID删除用户")
    public ApiResponse<Boolean> deleteUser(
            @Parameter(description = "用户ID", required = true)
            @PathVariable @NotNull(message = "用户ID不能为空") Long id) {
        try {
            Boolean result = userService.deleteUser(id);
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Operation(summary = "获取用户详情", description = "根据ID获取用户详细信息")
    @GetMapping("/detail/{id}")
    @PreAuthorize("hasAuthority('user:view')")
    @OperationLog(module = "用户管理", operation = "查看用户详情", description = "根据ID获取用户详细信息")
    public ApiResponse<UserDetailResult> getUserDetail(
            @Parameter(description = "用户ID", required = true)
            @PathVariable @NotNull(message = "用户ID不能为空") Long id) {
        try {
            UserDetailResult result = userService.getUserDetail(id);
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Operation(summary = "分页查询用户", description = "分页查询用户列表")
    @PostMapping("/page")
    @PreAuthorize("hasAuthority('user:list')")
    @OperationLog(module = "用户管理", operation = "分页查询用户", description = "分页查询用户列表")
    public ApiResponse<IPage<UserResult>> getUserPage(
            @Parameter(description = "查询参数") @RequestBody UserQueryParam param,
            @Parameter(description = "页码", example = "1") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "页大小", example = "10") @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            IPage<UserResult> result = userService.getUserPage(param, pageNum, pageSize);
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Operation(summary = "检查用户名是否存在", description = "检查指定用户名是否已存在")
    @GetMapping("/check-username")
    @PreAuthorize("hasAuthority('user:check-username')")
    @OperationLog(module = "用户管理", operation = "检查用户名", description = "检查指定用户名是否已存在")
    public ApiResponse<Boolean> checkUsername(
            @Parameter(description = "用户名", required = true)
            @RequestParam @NotNull(message = "用户名不能为空") String username) {
        try {
            Boolean exists = userService.existsByUsername(username);
            return ApiResponse.success(exists);
        } catch (Exception e) {
            return ApiResponse.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Operation(summary = "检查邮箱是否存在", description = "检查指定邮箱是否已存在")
    @GetMapping("/check-email")
    @PreAuthorize("hasAuthority('user:check-email')")
    @OperationLog(module = "用户管理", operation = "检查邮箱", description = "检查指定邮箱是否已存在")
    public ApiResponse<Boolean> checkEmail(
            @Parameter(description = "邮箱", required = true)
            @RequestParam @NotNull(message = "邮箱不能为空") String email) {
        try {
            Boolean exists = userService.existsByEmail(email);
            return ApiResponse.success(exists);
        } catch (Exception e) {
            return ApiResponse.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Operation(summary = "检查手机号是否存在", description = "检查指定手机号是否已存在")
    @GetMapping("/check-phone")
    @PreAuthorize("hasAuthority('user:check-phone')")
    @OperationLog(module = "用户管理", operation = "检查手机号", description = "检查指定手机号是否已存在")
    public ApiResponse<Boolean> checkPhone(
            @Parameter(description = "手机号", required = true)
            @RequestParam @NotNull(message = "手机号不能为空") String phone) {
        try {
            Boolean exists = userService.existsByPhone(phone);
            return ApiResponse.success(exists);
        } catch (Exception e) {
            return ApiResponse.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Operation(summary = "更新用户状态", description = "启用或禁用用户")
    @PostMapping("/status")
    @DuplicateSubmit(
            expireTime = 3,              // 3秒内不允许重复提交
            message = "操作过于频繁，请稍后重试",
            includeUserInfo = false       // 不包含用户信息
    )
    @PreAuthorize("hasAuthority('user:status')")
    @OperationLog(module = "用户管理", operation = "更新用户状态", description = "启用或禁用用户")
    public ApiResponse<Boolean> updateUserStatus(@Parameter(description = "更新状态参数", required = true)
            @RequestBody UserStatusParam param) {
        try {
            Boolean result = userService.updateUserStatus(param);
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Operation(summary = "重置用户密码", description = "重置指定用户的密码")
    @PostMapping("/reset-password")
    @DuplicateSubmit(
            expireTime = 3,              // 3秒内不允许重复提交
            message = "操作过于频繁，请稍后重试",
            includeUserInfo = false       // 不包含用户信息
    )
    @PreAuthorize("hasAuthority('user:reset-password')")
    @OperationLog(module = "用户管理", operation = "重置用户密码", description = "重置指定用户的密码")
    public ApiResponse<Boolean> resetPassword(
            @Parameter(description = "重置用户密码参数", required = true) @RequestBody UserRestPasswordParam param) {
        try {
            Boolean result = userService.resetPassword(param);
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }


    @Operation(summary = "获取用户角色", description = "获取用户的角色列表")
    @GetMapping("/roles/{userId}")
    @PreAuthorize("hasAuthority('user:roles')")
    @OperationLog(module = "用户管理", operation = "获取用户角色", description = "获取用户的角色列表")
    public ApiResponse<Long[]> getUserRoles(
            @Parameter(description = "用户ID", required = true)
            @PathVariable @NotNull(message = "用户ID不能为空") Long userId) {
        try {
            Long[] roleIds = userService.getUserRoles(userId);
            return ApiResponse.success(roleIds);
        } catch (Exception e) {
            return ApiResponse.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Operation(summary = "移除用户角色", description = "移除用户的指定角色")
    @GetMapping("/remove-role/{userId}/{roleId}")
    @PreAuthorize("hasAuthority('user:remove-role')")
    @OperationLog(module = "用户管理", operation = "移除用户角色", description = "移除用户的指定角色")
    public ApiResponse<Boolean> removeUserRole(
            @Parameter(description = "用户ID", required = true)
            @PathVariable @NotNull(message = "用户ID不能为空") Long userId,
            @Parameter(description = "角色ID", required = true)
            @PathVariable @NotNull(message = "角色ID不能为空") Long roleId) {
        try {
            Boolean result = userService.removeUserRole(userId, roleId);
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }
}
