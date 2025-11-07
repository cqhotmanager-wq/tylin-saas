package com.tylin.saas.system.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.tylin.common.constant.HttpStatus;
import com.tylin.common.response.ApiResponse;

import com.tylin.request.annotation.DuplicateSubmit;
import com.tylin.saas.sdk.log.annotation.OperationLog;
import com.tylin.saas.system.domain.param.department.*;
import com.tylin.saas.system.domain.result.department.DepartmentDetailResult;
import com.tylin.saas.system.domain.result.department.DepartmentResult;
import com.tylin.saas.system.domain.result.department.DepartmentSimpleResult;
import com.tylin.saas.system.service.DepartmentService;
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
 * 组织架构表 前端控制器
 * </p>
 *
 * @author reagan
 * @since 2025-01-27
 */
@Tag(name = "组织架构管理", description = "组织架构相关接口")
@RestController
@RequestMapping("/department")
@Validated
public class DepartmentController {

    @Autowired
    private DepartmentService departmentService;

    @Operation(summary = "创建部门", description = "创建新部门")
    @PostMapping("/create")
    @DuplicateSubmit(
            expireTime = 3,              // 3秒内不允许重复提交
            message = "操作过于频繁，请稍后重试",
            includeUserInfo = false       // 不包含用户信息
    )
    @PreAuthorize("hasAuthority('department:add')")
    @OperationLog(module = "组织架构管理", operation = "创建部门", description = "创建新部门")
    public ApiResponse<Long> createDepartment(@Valid @RequestBody DepartmentCreateParam param) {
        try {
            Long departmentId = departmentService.createDepartment(param);
            return ApiResponse.success(departmentId);
        } catch (Exception e) {
            return ApiResponse.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Operation(summary = "更新部门", description = "更新部门信息")
    @PostMapping("/update")
    @DuplicateSubmit(
            expireTime = 3,              // 3秒内不允许重复提交
            message = "操作过于频繁，请稍后重试",
            includeUserInfo = false       // 不包含用户信息
    )
    @PreAuthorize("hasAuthority('department:edit')")
    @OperationLog(module = "组织架构管理", operation = "更新部门", description = "更新部门信息")
    public ApiResponse<Boolean> updateDepartment(@Valid @RequestBody DepartmentUpdateParam param) {
        try {
            Boolean result = departmentService.updateDepartment(param);
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Operation(summary = "删除部门", description = "根据ID删除部门")
    @GetMapping("/delete/{id}")
    @PreAuthorize("hasAuthority('department:delete')")
    @OperationLog(module = "组织架构管理", operation = "删除部门", description = "根据ID删除部门")
    public ApiResponse<Boolean> deleteDepartment(
            @Parameter(description = "部门ID", required = true)
            @PathVariable @NotNull(message = "部门ID不能为空") Long id) {
        try {
            Boolean result = departmentService.deleteDepartment(id);
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Operation(summary = "获取部门详情", description = "根据ID获取部门详细信息")
    @GetMapping("/detail/{id}")
    @PreAuthorize("hasAuthority('department:view')")
    @OperationLog(module = "组织架构管理", operation = "查看部门详情", description = "根据ID获取部门详细信息")
    public ApiResponse<DepartmentDetailResult> getDepartmentDetail(
            @Parameter(description = "部门ID", required = true)
            @PathVariable @NotNull(message = "部门ID不能为空") Long id) {
        try {
            DepartmentDetailResult result = departmentService.getDepartmentDetail(id);
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Operation(summary = "分页查询部门", description = "分页查询部门列表")
    @PostMapping("/page")
    @PreAuthorize("hasAuthority('department:list')")
    @OperationLog(module = "组织架构管理", operation = "分页查询部门", description = "分页查询部门列表")
    public ApiResponse<IPage<DepartmentResult>> getDepartmentPage(
            @Parameter(description = "查询参数") @RequestBody DepartmentQueryParam param,
            @Parameter(description = "页码", example = "1") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "页大小", example = "10") @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            IPage<DepartmentResult> result = departmentService.getDepartmentPage(param, pageNum, pageSize);
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Operation(summary = "获取部门树形结构", description = "获取部门树形结构列表")
    @GetMapping("/tree")
    @PreAuthorize("hasAuthority('department:tree')")
    @OperationLog(module = "组织架构管理", operation = "获取部门树", description = "获取部门树形结构列表")
    public ApiResponse<List<DepartmentResult>> getDepartmentTree() {
        try {
            List<DepartmentResult> result = departmentService.getDepartmentTree();
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Operation(summary = "获取子部门列表", description = "根据父部门ID获取子部门列表")
    @GetMapping("/children/{parentId}")
    @PreAuthorize("hasAuthority('department:children')")
    @OperationLog(module = "组织架构管理", operation = "获取子部门", description = "根据父部门ID获取子部门列表")
    public ApiResponse<List<DepartmentSimpleResult>> getChildrenDepartments(
            @Parameter(description = "父部门ID", required = true)
            @PathVariable @NotNull(message = "父部门ID不能为空") Long parentId) {
        try {
            List<DepartmentSimpleResult> result = departmentService.getChildrenDepartments(parentId);
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Operation(summary = "检查部门编码是否存在", description = "检查指定部门编码是否已存在")
    @GetMapping("/check-code")
    @PreAuthorize("hasAuthority('department:check-code')")
    @OperationLog(module = "组织架构管理", operation = "检查部门编码", description = "检查指定部门编码是否已存在")
    public ApiResponse<Boolean> checkDepartmentCode(
            @Parameter(description = "部门编码", required = true)
            @RequestParam @NotNull(message = "部门编码不能为空") String departmentCode) {
        try {
            Boolean exists = departmentService.existsByDepartmentCode(departmentCode);
            return ApiResponse.success(exists);
        } catch (Exception e) {
            return ApiResponse.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Operation(summary = "更新部门状态", description = "启用或禁用部门")
    @PostMapping("/status")
    @DuplicateSubmit(
            expireTime = 3,              // 3秒内不允许重复提交
            message = "操作过于频繁，请稍后重试",
            includeUserInfo = false       // 不包含用户信息
    )
    @PreAuthorize("hasAuthority('department:status')")
    @OperationLog(module = "组织架构管理", operation = "更新部门状态", description = "启用或禁用部门")
    public ApiResponse<Boolean> updateDepartmentStatus(
            @Parameter(description = "部门状态参数", required = true)
            @RequestBody DepartmentStatusParam param) {
        try {
            Boolean result = departmentService.updateDepartmentStatus(param);
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Operation(summary = "获取所有启用的部门", description = "获取所有启用状态的部门列表")
    @GetMapping("/enabled")
    @PreAuthorize("hasAuthority('department:enabled')")
    @OperationLog(module = "组织架构管理", operation = "获取启用部门", description = "获取所有启用状态的部门列表")
    public ApiResponse<List<DepartmentSimpleResult>> getAllEnabledDepartments() {
        try {
            List<DepartmentSimpleResult> result = departmentService.getAllEnabledDepartments();
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }
}
