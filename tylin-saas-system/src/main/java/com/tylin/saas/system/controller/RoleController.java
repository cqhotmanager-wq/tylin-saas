package com.tylin.saas.system.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.tylin.common.constant.HttpStatus;
import com.tylin.common.response.ApiResponse;
import com.tylin.request.annotation.DuplicateSubmit;
import com.tylin.saas.sdk.log.annotation.OperationLog;
import com.tylin.saas.system.domain.param.role.RoleCreateParam;
import com.tylin.saas.system.domain.param.role.RoleQueryParam;
import com.tylin.saas.system.domain.param.role.RoleStatusParam;
import com.tylin.saas.system.domain.param.role.RoleUpdateParam;

import com.tylin.saas.system.domain.result.role.RoleDetailResult;
import com.tylin.saas.system.domain.result.role.RoleResult;
import com.tylin.saas.system.service.RoleService;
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
 * 系统角色表 前端控制器
 * </p>
 *
 * @author reagan
 * @since 2025-09-12
 */
@Tag(name = "角色管理", description = "角色相关接口")
@RestController
@RequestMapping("/role")
@Validated
public class RoleController {

    @Autowired
    private RoleService roleService;

    @Operation(summary = "创建角色", description = "创建新角色")
    @PostMapping("/create")
    @DuplicateSubmit(
            expireTime = 3,              // 3秒内不允许重复提交
            message = "操作过于频繁，请稍后重试",
            includeUserInfo = false       // 不包含用户信息
    )
    @PreAuthorize("hasAuthority('role:add')")
    @OperationLog(module = "角色管理", operation = "创建角色", description = "创建新角色")
    public ApiResponse<Long> createRole(@Valid @RequestBody RoleCreateParam param) {
        try {
            Long roleId = roleService.createRole(param);
            return ApiResponse.success(roleId);
        } catch (Exception e) {
            return ApiResponse.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Operation(summary = "更新角色", description = "更新角色信息")
    @PostMapping("/update")
    @DuplicateSubmit(
            expireTime = 3,              // 3秒内不允许重复提交
            message = "操作过于频繁，请稍后重试",
            includeUserInfo = false       // 不包含用户信息
    )
    @PreAuthorize("hasAuthority('role:edit')")
    @OperationLog(module = "角色管理", operation = "更新角色", description = "更新角色信息")
    public ApiResponse<Boolean> updateRole(@Valid @RequestBody RoleUpdateParam param) {
        try {
            Boolean result = roleService.updateRole(param);
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Operation(summary = "删除角色", description = "根据ID删除角色")
    @GetMapping("/delete/{id}")
    @PreAuthorize("hasAuthority('role:delete')")
    @OperationLog(module = "角色管理", operation = "删除角色", description = "根据ID删除角色")
    public ApiResponse<Boolean> deleteRole(
            @Parameter(description = "角色ID", required = true)
            @PathVariable @NotNull(message = "角色ID不能为空") Long id) {
        try {
            Boolean result = roleService.deleteRole(id);
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Operation(summary = "获取角色详情", description = "根据ID获取角色详细信息")
    @GetMapping("/detail/{id}")
    @PreAuthorize("hasAuthority('role:view')")
    @OperationLog(module = "角色管理", operation = "查看角色详情", description = "根据ID获取角色详细信息")
    public ApiResponse<RoleDetailResult> getRoleDetail(
            @Parameter(description = "角色ID", required = true)
            @PathVariable @NotNull(message = "角色ID不能为空") Long id) {
        try {
            RoleDetailResult result = roleService.getRoleDetail(id);
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Operation(summary = "分页查询角色", description = "分页查询角色列表")
    @GetMapping("/page")
    @PreAuthorize("hasAuthority('role:list')")
    @OperationLog(module = "角色管理", operation = "分页查询角色", description = "分页查询角色列表")
    public ApiResponse<IPage<RoleResult>> getRolePage(
            @Parameter(description = "查询参数") RoleQueryParam param,
            @Parameter(description = "页码", example = "1") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "页大小", example = "10") @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            IPage<RoleResult> result = roleService.getRolePage(param, pageNum, pageSize);
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Operation(summary = "检查角色编码是否存在", description = "检查指定角色编码是否已存在")
    @GetMapping("/check-code")
    @PreAuthorize("hasAuthority('role:check-code')")
    @OperationLog(module = "角色管理", operation = "检查角色编码", description = "检查指定角色编码是否已存在")
    public ApiResponse<Boolean> checkRoleCode(
            @Parameter(description = "角色编码", required = true)
            @RequestParam @NotNull(message = "角色编码不能为空") String roleCode) {
        try {
            Boolean exists = roleService.existsByRoleCode(roleCode);
            return ApiResponse.success(exists);
        } catch (Exception e) {
            return ApiResponse.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Operation(summary = "检查角色名称是否存在", description = "检查指定角色名称是否已存在")
    @GetMapping("/check-name")
    @PreAuthorize("hasAuthority('role:check-name')")
    @OperationLog(module = "角色管理", operation = "检查角色名称", description = "检查指定角色名称是否已存在")
    public ApiResponse<Boolean> checkRoleName(
            @Parameter(description = "角色名称", required = true)
            @RequestParam @NotNull(message = "角色名称不能为空") String roleName) {
        try {
            Boolean exists = roleService.existsByRoleName(roleName);
            return ApiResponse.success(exists);
        } catch (Exception e) {
            return ApiResponse.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Operation(summary = "更新角色状态", description = "启用或禁用角色")
    @PostMapping("/status")
    @DuplicateSubmit(
            expireTime = 3,              // 3秒内不允许重复提交
            message = "操作过于频繁，请稍后重试",
            includeUserInfo = false       // 不包含用户信息
    )
    @PreAuthorize("hasAuthority('role:status')")
    @OperationLog(module = "角色管理", operation = "更新角色状态", description = "启用或禁用角色")
    public ApiResponse<Boolean> updateRoleStatus(
            @Parameter(description = "更新状态参数", required = true) @RequestBody RoleStatusParam param) {
        try {
            Boolean result = roleService.updateRoleStatus(param);
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }


    @Operation(summary = "获取角色权限", description = "获取角色的权限列表")
    @GetMapping("/permissions/{roleId}")
    @PreAuthorize("hasAuthority('role:permissions')")
    @OperationLog(module = "角色管理", operation = "获取角色权限", description = "获取角色的权限列表")
    public ApiResponse<Long[]> getRolePermissions(
            @Parameter(description = "角色ID", required = true)
            @PathVariable @NotNull(message = "角色ID不能为空") Long roleId) {
        try {
            Long[] permissionIds = roleService.getRolePermissions(roleId);
            return ApiResponse.success(permissionIds);
        } catch (Exception e) {
            return ApiResponse.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }
}
