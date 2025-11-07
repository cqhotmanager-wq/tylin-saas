package com.tylin.saas.system.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.tylin.common.constant.HttpStatus;
import com.tylin.common.response.ApiResponse;

import com.tylin.request.annotation.DuplicateSubmit;
import com.tylin.saas.sdk.log.annotation.OperationLog;
import com.tylin.saas.system.domain.param.notice.NoticeCreateParam;
import com.tylin.saas.system.domain.param.notice.NoticeQueryParam;
import com.tylin.saas.system.domain.param.notice.NoticeStatusUpdateParam;
import com.tylin.saas.system.domain.param.notice.NoticeUpdateParam;
import com.tylin.saas.system.domain.result.notice.NoticeDetailResult;
import com.tylin.saas.system.domain.result.notice.NoticeResult;
import com.tylin.saas.system.service.NoticeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * <p>
 * 系统公告管理 前端控制器
 * </p>
 *
 * @author reagan
 * @since 2025-09-12
 */
@Tag(name = "公告管理", description = "公告相关接口")
@RestController
@RequestMapping("/notice")
@Validated
public class NoticeController {

    @Autowired
    private NoticeService noticeService;

    @Operation(summary = "创建公告", description = "创建新的系统公告")
    @PostMapping("/create")
    @DuplicateSubmit(
            expireTime = 3,              // 3秒内不允许重复提交
            message = "操作过于频繁，请稍后重试",
            includeUserInfo = false       // 不包含用户信息
    )
    @PreAuthorize("hasAuthority('notice:add')")
    @OperationLog(module = "公告管理", operation = "创建公告", description = "创建新的系统公告")
    public ApiResponse<Long> createNotice(@Valid @RequestBody NoticeCreateParam param) {
        try {
            Long noticeId = noticeService.createNotice(param);
            return ApiResponse.success(noticeId);
        } catch (Exception e) {
            return ApiResponse.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Operation(summary = "更新公告", description = "更新公告信息")
    @PostMapping("/update")
    @DuplicateSubmit(
            expireTime = 3,              // 3秒内不允许重复提交
            message = "操作过于频繁，请稍后重试",
            includeUserInfo = false       // 不包含用户信息
    )
    @PreAuthorize("hasAuthority('notice:edit')")
    @OperationLog(module = "公告管理", operation = "更新公告", description = "更新公告信息")
    public ApiResponse<Boolean> updateNotice(@Valid @RequestBody NoticeUpdateParam param) {
        try {
            Boolean result = noticeService.updateNotice(param);
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Operation(summary = "删除公告", description = "根据ID删除公告")
    @GetMapping("/delete/{id}")
    @PreAuthorize("hasAuthority('notice:delete')")
    @OperationLog(module = "公告管理", operation = "删除公告", description = "根据ID删除公告")
    public ApiResponse<Boolean> deleteNotice(
            @Parameter(description = "公告ID", required = true)
            @PathVariable @NotNull(message = "公告ID不能为空") Long id) {
        try {
            Boolean result = noticeService.deleteNotice(id);
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Operation(summary = "获取公告详情", description = "根据ID获取公告详细信息")
    @GetMapping("/detail/{id}")
    @PreAuthorize("hasAuthority('notice:view')")
    @OperationLog(module = "公告管理", operation = "查看公告详情", description = "根据ID获取公告详细信息")
    public ApiResponse<NoticeDetailResult> getNoticeDetail(
            @Parameter(description = "公告ID", required = true)
            @PathVariable @NotNull(message = "公告ID不能为空") Long id) {
        try {
            NoticeDetailResult result = noticeService.getNoticeDetail(id);
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Operation(summary = "分页查询公告", description = "分页查询公告列表")
    @PostMapping("/page")
    @PreAuthorize("hasAuthority('notice:list')")
    @OperationLog(module = "公告管理", operation = "分页查询公告", description = "分页查询公告列表")
    public ApiResponse<IPage<NoticeResult>> getNoticePage(
            @Parameter(description = "查询参数") @RequestBody NoticeQueryParam param,
            @Parameter(description = "页码", example = "1") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "页大小", example = "10") @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            IPage<NoticeResult> result = noticeService.getNoticePage(param, pageNum, pageSize);
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Operation(summary = "更新公告状态", description = "启用或禁用公告")
    @PostMapping("/status")
    @DuplicateSubmit(
            expireTime = 3,              // 3秒内不允许重复提交
            message = "操作过于频繁，请稍后重试",
            includeUserInfo = false       // 不包含用户信息
    )
    @PreAuthorize("hasAuthority('notice:status')")
    @OperationLog(module = "公告管理", operation = "更新公告状态", description = "启用或禁用公告")
    public ApiResponse<Boolean> updateNoticeStatus(@Valid @RequestBody NoticeStatusUpdateParam param) {
        try {
            Boolean result = noticeService.updateNoticeStatus(param);
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Operation(summary = "获取未读公告数量", description = "获取用户的未读公告数量")
    @GetMapping("/unread-count/{userId}")
    @PreAuthorize("hasAuthority('notice:unread-count')")
    @OperationLog(module = "公告管理", operation = "获取未读公告数量", description = "获取用户的未读公告数量")
    public ApiResponse<Long> getUnreadNoticeCount(
            @Parameter(description = "用户ID", required = true)
            @PathVariable @NotNull(message = "用户ID不能为空") Long userId) {
        try {
            Long count = noticeService.getUnreadNoticeCount(userId);
            return ApiResponse.success(count);
        } catch (Exception e) {
            return ApiResponse.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Operation(summary = "获取用户公告", description = "获取用户相关的公告列表")
    @GetMapping("/user/{userId}")
    @PreAuthorize("hasAuthority('notice:user-list')")
    @OperationLog(module = "公告管理", operation = "获取用户公告", description = "获取用户相关的公告列表")
    public ApiResponse<IPage<NoticeResult>> getUserNotices(
            @Parameter(description = "用户ID", required = true)
            @PathVariable @NotNull(message = "用户ID不能为空") Long userId,
            @Parameter(description = "页码", example = "1") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "页大小", example = "10") @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            IPage<NoticeResult> result = noticeService.getUserNotices(userId, pageNum, pageSize);
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Operation(summary = "标记公告为已读", description = "将指定公告标记为已读")
    @PostMapping("/mark-read/{id}")
    @PreAuthorize("hasAuthority('notice:mark-read')")
    @OperationLog(module = "公告管理", operation = "标记公告为已读", description = "将指定公告标记为已读")
    public ApiResponse<Boolean> markNoticeAsRead(
            @Parameter(description = "公告ID", required = true)
            @PathVariable @NotNull(message = "公告ID不能为空") Long id,
            @Parameter(description = "用户ID", required = true)
            @RequestParam @NotNull(message = "用户ID不能为空") Long userId) {
        try {
            Boolean result = noticeService.markNoticeAsRead(id, userId);
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Operation(summary = "批量标记公告为已读", description = "将多个公告标记为已读")
    @PostMapping("/batch-mark-read")
    @PreAuthorize("hasAuthority('notice:batch-mark-read')")
    @OperationLog(module = "公告管理", operation = "批量标记公告为已读", description = "将多个公告标记为已读")
    public ApiResponse<Boolean> markNoticesAsRead(
            @Parameter(description = "公告ID列表", required = true)
            @RequestBody @NotEmpty(message = "公告ID列表不能为空") List<Long> ids,
            @Parameter(description = "用户ID", required = true)
            @RequestParam @NotNull(message = "用户ID不能为空") Long userId) {
        try {
            Boolean result = noticeService.markNoticesAsRead(ids, userId);
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Operation(summary = "获取公告接收用户", description = "获取指定公告的接收用户列表")
    @GetMapping("/receivers/{noticeId}")
    @PreAuthorize("hasAuthority('notice:receivers')")
    @OperationLog(module = "公告管理", operation = "获取公告接收用户", description = "获取指定公告的接收用户列表")
    public ApiResponse<List<Long>> getNoticeReceivers(
            @Parameter(description = "公告ID", required = true)
            @PathVariable @NotNull(message = "公告ID不能为空") Long noticeId) {
        try {
            List<Long> receivers = noticeService.getNoticeReceivers(noticeId);
            return ApiResponse.success(receivers);
        } catch (Exception e) {
            return ApiResponse.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }
}
