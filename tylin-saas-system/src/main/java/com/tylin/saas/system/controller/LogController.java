package com.tylin.saas.system.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.tylin.common.constant.HttpStatus;
import com.tylin.common.response.ApiResponse;
import com.tylin.saas.sdk.log.annotation.OperationLog;
import com.tylin.saas.sdk.log.domain.param.LogQueryParam;
import com.tylin.saas.sdk.log.domain.result.LogResult;
import com.tylin.saas.sdk.log.service.UnifiedLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotNull;

/**
 * <p>
 * 系统日志表 前端控制器
 * </p>
 *
 * @author reagan
 * @since 2025-01-27
 */
@Tag(name = "系统日志管理", description = "系统日志的查询、删除等操作")
@RestController
@RequestMapping("/log")
@Validated
public class LogController {

    @Autowired
    private UnifiedLogService unifiedLogService;

    /**
     * 分页查询日志
     *
     * @param param 查询参数
     * @param pageNum 页码
     * @param pageSize 页大小
     * @return 分页结果
     */
    @Operation(summary = "分页查询日志", description = "根据条件分页查询系统日志")
    @PostMapping("/page")
    @PreAuthorize("hasAuthority('log:list')")
    @OperationLog(module = "系统日志管理", operation = "分页查询日志", description = "根据条件分页查询系统日志")
    public ApiResponse<IPage<LogResult>> getLogPage(
            @Parameter(description = "查询参数") @RequestBody LogQueryParam param,
            @Parameter(description = "页码", example = "1") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "页大小", example = "10") @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            IPage<LogResult> result = unifiedLogService.getLogPage(param, pageNum, pageSize);
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    /**
     * 根据ID查询日志详情
     *
     * @param id 日志ID
     * @return 日志详情
     */
    @Operation(summary = "查询日志详情", description = "根据日志ID查询日志详细信息")
    @GetMapping("/detail/{id}")
    @PreAuthorize("hasAuthority('log:view')")
    @OperationLog(module = "系统日志管理", operation = "查询日志详情", description = "根据日志ID查询日志详细信息")
    public ApiResponse<LogResult> getLogDetail(
            @Parameter(description = "日志ID", required = true)
            @PathVariable @NotNull(message = "日志ID不能为空") Long id) {
        try {
            LogResult result = unifiedLogService.getLogDetail(id);
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    /**
     * 删除日志
     *
     * @param id 日志ID
     */
    @Operation(summary = "删除日志", description = "根据日志ID删除单条日志")
    @GetMapping("/delete/{id}")
    @PreAuthorize("hasAuthority('log:delete')")
    @OperationLog(module = "系统日志管理", operation = "删除日志", description = "根据日志ID删除单条日志")
    public ApiResponse<Boolean> deleteLog(
            @Parameter(description = "日志ID", required = true)
            @PathVariable @NotNull(message = "日志ID不能为空") Long id) {
        try {
            Boolean result = unifiedLogService.deleteLog(id);
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    /**
     * 批量删除日志
     *
     * @param ids 日志ID列表
     */
    @Operation(summary = "批量删除日志", description = "根据日志ID列表批量删除日志")
    @PostMapping("/batch")
    @PreAuthorize("hasAuthority('log:delete')")
    @OperationLog(module = "系统日志管理", operation = "批量删除日志", description = "根据日志ID列表批量删除日志")
    public ApiResponse<Boolean> deleteLogs(@RequestBody Long[] ids) {
        try {
            Boolean result = unifiedLogService.deleteLogs(ids);
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    /**
     * 清理过期日志
     *
     * @param days 保留天数
     */
    @Operation(summary = "清理过期日志", description = "清理指定天数之前的过期日志")
    @PostMapping("/clean/{days}")
    @PreAuthorize("hasAuthority('log:clean')")
    @OperationLog(module = "系统日志管理", operation = "清理过期日志", description = "清理指定天数之前的过期日志")
    public ApiResponse<Boolean> cleanExpiredLogs(
            @Parameter(description = "保留天数", example = "30")
            @PathVariable @NotNull(message = "保留天数不能为空") Integer days) {
        try {
            Boolean result = unifiedLogService.cleanExpiredLogs(days);
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    /**
     * 获取当前日志存储方式
     *
     * @return 当前存储方式
     */
    @Operation(summary = "获取当前存储方式", description = "获取当前日志存储方式配置")
    @GetMapping("/storage-type")
    @PreAuthorize("hasAuthority('log:view')")
    public ApiResponse<String> getCurrentStorageType() {
        try {
            String storageType = unifiedLogService.getCurrentStorageType();
            return ApiResponse.success(storageType);
        } catch (Exception e) {
            return ApiResponse.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }
}
