package com.tylin.saas.system.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.tylin.common.constant.HttpStatus;
import com.tylin.common.response.ApiResponse;
import com.tylin.request.annotation.DuplicateSubmit;
import com.tylin.saas.sdk.log.annotation.OperationLog;
import com.tylin.saas.system.domain.param.permission.PermissionCreateParam;
import com.tylin.saas.system.domain.param.permission.PermissionQueryParam;
import com.tylin.saas.system.domain.param.permission.PermissionUpdateParam;

import com.tylin.saas.system.domain.result.permission.PermissionDetailResult;
import com.tylin.saas.system.domain.result.permission.PermissionResult;
import com.tylin.saas.system.service.PermissionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * <p>
 * 系统权限表 前端控制器
 * </p>
 *
 * @author reagan
 * @since 2025-09-12
 */
@Tag(name = "权限管理", description = "权限相关接口")
@RestController
@RequestMapping("/permission")
@Validated
public class PermissionController {

    @Autowired
    private PermissionService permissionService;

    @Operation(summary = "创建权限", description = "创建新权限")
    @PostMapping("/create")
    @DuplicateSubmit(
            expireTime = 3,              // 3秒内不允许重复提交
            message = "操作过于频繁，请稍后重试",
            includeUserInfo = false       // 不包含用户信息
    )
    @PreAuthorize("hasAuthority('permission:add')")
    @OperationLog(module = "权限管理", operation = "创建权限", description = "创建新权限")
    public ApiResponse<Long> createPermission(@Valid @RequestBody PermissionCreateParam param) {
        try {
            Long permissionId = permissionService.createPermission(param);
            return ApiResponse.success(permissionId);
        } catch (Exception e) {
            return ApiResponse.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Operation(summary = "更新权限", description = "更新权限信息")
    @PostMapping("/update")
    @DuplicateSubmit(
            expireTime = 3,              // 3秒内不允许重复提交
            message = "操作过于频繁，请稍后重试",
            includeUserInfo = false       // 不包含用户信息
    )
    @PreAuthorize("hasAuthority('permission:edit')")
    @OperationLog(module = "权限管理", operation = "更新权限", description = "更新权限信息")
    public ApiResponse<Boolean> updatePermission(@Valid @RequestBody PermissionUpdateParam param) {
        try {
            Boolean result = permissionService.updatePermission(param);
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Operation(summary = "删除权限", description = "根据ID删除权限")
    @GetMapping("/delete/{id}")
    @PreAuthorize("hasAuthority('permission:delete')")
    @OperationLog(module = "权限管理", operation = "删除权限", description = "根据ID删除权限")
    public ApiResponse<Boolean> deletePermission(
            @Parameter(description = "权限ID", required = true)
            @PathVariable @NotNull(message = "权限ID不能为空") Long id) {
        try {
            Boolean result = permissionService.deletePermission(id);
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Operation(summary = "获取权限详情", description = "根据ID获取权限详细信息")
    @GetMapping("/detail/{id}")
    @PreAuthorize("hasAuthority('permission:view')")
    @OperationLog(module = "权限管理", operation = "查看权限详情", description = "根据ID获取权限详细信息")
    public ApiResponse<PermissionDetailResult> getPermissionDetail(
            @Parameter(description = "权限ID", required = true)
            @PathVariable @NotNull(message = "权限ID不能为空") Long id) {
        try {
            PermissionDetailResult result = permissionService.getPermissionDetail(id);
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Operation(summary = "分页查询权限", description = "分页查询权限列表")
    @GetMapping("/page")
    @PreAuthorize("hasAuthority('permission:list')")
    @OperationLog(module = "权限管理", operation = "分页查询权限", description = "分页查询权限列表")
    public ApiResponse<IPage<PermissionResult>> getPermissionPage(
            @Parameter(description = "查询参数") PermissionQueryParam param,
            @Parameter(description = "页码", example = "1") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "页大小", example = "10") @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            IPage<PermissionResult> result = permissionService.getPermissionPage(param, pageNum, pageSize);
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Operation(summary = "获取权限树", description = "获取权限树形结构")
    @GetMapping("/tree")
    @PreAuthorize("hasAuthority('permission:tree')")
    @OperationLog(module = "权限管理", operation = "获取权限树", description = "获取权限树形结构")
    public ApiResponse<List<PermissionResult>> getPermissionTree() {
        try {
            List<PermissionResult> result = permissionService.getPermissionTree();
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Operation(summary = "检查权限编码是否存在", description = "检查指定权限编码是否已存在")
    @GetMapping("/check-code")
    @PreAuthorize("hasAuthority('permission:check-code')")
    @OperationLog(module = "权限管理", operation = "检查权限编码", description = "检查指定权限编码是否已存在")
    public ApiResponse<Boolean> checkPermCode(
            @Parameter(description = "权限编码", required = true)
            @RequestParam @NotNull(message = "权限编码不能为空") String permCode) {
        try {
            Boolean exists = permissionService.existsByPermCode(permCode);
            return ApiResponse.success(exists);
        } catch (Exception e) {
            return ApiResponse.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Operation(summary = "检查权限名称是否存在", description = "检查指定权限名称是否已存在")
    @GetMapping("/check-name")
    @PreAuthorize("hasAuthority('permission:check-name')")
    @OperationLog(module = "权限管理", operation = "检查权限名称", description = "检查指定权限名称是否已存在")
    public ApiResponse<Boolean> checkPermName(
            @Parameter(description = "权限名称", required = true)
            @RequestParam @NotNull(message = "权限名称不能为空") String permName) {
        try {
            Boolean exists = permissionService.existsByPermName(permName);
            return ApiResponse.success(exists);
        } catch (Exception e) {
            return ApiResponse.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Operation(summary = "根据父ID获取权限", description = "根据父权限ID获取子权限列表")
    @GetMapping("/children/{parentId}")
    @PreAuthorize("hasAuthority('permission:view-children')")
    @OperationLog(module = "权限管理", operation = "获取子权限", description = "根据父权限ID获取子权限列表")
    public ApiResponse<List<PermissionResult>> getPermissionsByParentId(
            @Parameter(description = "父权限ID", required = true)
            @PathVariable @NotNull(message = "父权限ID不能为空") Long parentId) {
        try {
            List<PermissionResult> result = permissionService.getPermissionsByParentId(parentId);
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Operation(summary = "根据模块获取权限", description = "根据模块名称获取权限列表")
    @GetMapping("/module/{module}")
    @PreAuthorize("hasAuthority('permission:view-module')")
    @OperationLog(module = "权限管理", operation = "根据模块获取权限", description = "根据模块名称获取权限列表")
    public ApiResponse<List<PermissionResult>> getPermissionsByModule(
            @Parameter(description = "模块名称", required = true)
            @PathVariable @NotNull(message = "模块名称不能为空") String module) {
        try {
            List<PermissionResult> result = permissionService.getPermissionsByModule(module);
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Operation(summary = "根据类型获取权限", description = "根据权限类型获取权限列表")
    @GetMapping("/type/{type}")
    @PreAuthorize("hasAuthority('permission:view-type')")
    @OperationLog(module = "权限管理", operation = "根据类型获取权限", description = "根据权限类型获取权限列表")
    public ApiResponse<List<PermissionResult>> getPermissionsByType(
            @Parameter(description = "权限类型", required = true)
            @PathVariable @NotNull(message = "权限类型不能为空") Integer type) {
        try {
            List<PermissionResult> result = permissionService.getPermissionsByType(type);
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }
}
