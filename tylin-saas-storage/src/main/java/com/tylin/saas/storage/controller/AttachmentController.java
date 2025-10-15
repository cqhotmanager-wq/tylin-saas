package com.tylin.saas.storage.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.tylin.common.constant.HttpStatus;
import com.tylin.common.response.ApiResponse;
import com.tylin.saas.storage.domain.param.attachment.AttachmentQueryParam;
import com.tylin.saas.storage.domain.param.attachment.AttachmentStatusParam;
import com.tylin.saas.storage.domain.param.attachment.AttachmentUpdateParam;
import com.tylin.saas.storage.domain.result.attachment.AttachmentDetailResult;
import com.tylin.saas.storage.domain.result.attachment.AttachmentResult;
import com.tylin.saas.sdk.log.annotation.OperationLog;
import com.tylin.saas.storage.service.AttachmentService;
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
 * 附件管理 前端控制器
 * </p>
 *
 * @author reagan
 * @since 2025-01-27
 */
@Tag(name = "附件管理", description = "附件管理相关接口")
@RestController
@RequestMapping("/attachment")
@Validated
public class AttachmentController {

    @Autowired
    private AttachmentService attachmentService;

    @Operation(summary = "更新附件信息", description = "更新附件的基本信息")
    @PostMapping("/update")
    @PreAuthorize("hasAuthority('attachment:edit')")
    @OperationLog(module = "附件管理", operation = "UPDATE", description = "更新附件信息", recordParams = true)
    public ApiResponse<Boolean> updateAttachment(@Valid @RequestBody AttachmentUpdateParam param) {
        try {
            Boolean result = attachmentService.updateAttachment(param);
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Operation(summary = "删除附件", description = "根据ID删除附件")
    @GetMapping("/delete/{id}")
    @PreAuthorize("hasAuthority('attachment:delete')")
    @OperationLog(module = "附件管理", operation = "DELETE", description = "删除附件", recordParams = true)
    public ApiResponse<Boolean> deleteAttachment(
            @Parameter(description = "附件ID", required = true)
            @PathVariable @NotNull(message = "附件ID不能为空") Long id) {
        try {
            Boolean result = attachmentService.deleteAttachment(id);
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Operation(summary = "批量删除附件", description = "批量删除多个附件")
    @PostMapping("/batch-delete")
    @PreAuthorize("hasAuthority('attachment:batch-delete')")
    @OperationLog(module = "附件管理", operation = "DELETE", description = "批量删除附件", recordParams = true)
    public ApiResponse<Boolean> batchDeleteAttachments(
            @Parameter(description = "附件ID列表", required = true)
            @RequestBody @NotNull(message = "附件ID列表不能为空") List<Long> ids) {
        try {
            Boolean result = attachmentService.batchDeleteAttachments(ids);
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Operation(summary = "获取附件详情", description = "根据ID获取附件详细信息")
    @GetMapping("/detail/{id}")
    @PreAuthorize("hasAuthority('attachment:view')")
    public ApiResponse<AttachmentDetailResult> getAttachmentDetail(
            @Parameter(description = "附件ID", required = true)
            @PathVariable @NotNull(message = "附件ID不能为空") Long id) {
        try {
            AttachmentDetailResult result = attachmentService.getAttachmentDetail(id);
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Operation(summary = "分页查询附件", description = "分页查询附件列表")
    @PostMapping("/page")
    @PreAuthorize("hasAuthority('attachment:list')")
    public ApiResponse<IPage<AttachmentResult>> getAttachmentPage(
            @Parameter(description = "查询参数") @RequestBody AttachmentQueryParam param,
            @Parameter(description = "页码", example = "1") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "页大小", example = "10") @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            IPage<AttachmentResult> result = attachmentService.getAttachmentPage(param, pageNum, pageSize);
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Operation(summary = "更新附件公开状态", description = "修改附件的公开访问状态")
    @PostMapping("/status")
    @PreAuthorize("hasAuthority('attachment:status')")
    @OperationLog(module = "附件管理", operation = "UPDATE", description = "更新附件公开状态", recordParams = true)
    public ApiResponse<Boolean> updateAttachmentStatus(
            @Parameter(description = "状态修改参数", required = true)
            @RequestBody AttachmentStatusParam param) {
        try {
            Boolean result = attachmentService.updateAttachmentStatus(param);
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Operation(summary = "根据业务获取附件列表", description = "根据业务类型和业务ID获取附件列表")
    @GetMapping("/list-by-biz")
    @PreAuthorize("hasAuthority('attachment:list-by-biz')")
    public ApiResponse<List<AttachmentResult>> getAttachmentsByBiz(
            @Parameter(description = "业务类型", required = true)
            @RequestParam @NotNull(message = "业务类型不能为空") String bizType,
            @Parameter(description = "业务主键ID")
            @RequestParam(value = "bizId", required = false) Long bizId) {
        try {
            List<AttachmentResult> result = attachmentService.getAttachmentsByBiz(bizType, bizId);
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Operation(summary = "获取文件下载URL", description = "获取文件的下载链接")
    @GetMapping("/download-url/{id}")
    @PreAuthorize("hasAuthority('attachment:download')")
    public ApiResponse<String> getDownloadUrl(
            @Parameter(description = "附件ID", required = true)
            @PathVariable @NotNull(message = "附件ID不能为空") Long id) {
        try {
            String downloadUrl = attachmentService.getDownloadUrl(id);
            return ApiResponse.success(downloadUrl);
        } catch (Exception e) {
            return ApiResponse.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Operation(summary = "获取文件预览URL", description = "获取文件的预览链接")
    @GetMapping("/preview-url/{id}")
    @PreAuthorize("hasAuthority('attachment:preview')")
    public ApiResponse<String> getPreviewUrl(
            @Parameter(description = "附件ID", required = true)
            @PathVariable @NotNull(message = "附件ID不能为空") Long id) {
        try {
            String previewUrl = attachmentService.getPreviewUrl(id);
            return ApiResponse.success(previewUrl);
        } catch (Exception e) {
            return ApiResponse.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Operation(summary = "获取附件统计信息", description = "获取附件的统计信息")
    @GetMapping("/statistics")
    @PreAuthorize("hasAuthority('attachment:statistics')")
    public ApiResponse<Object> getAttachmentStatistics() {
        try {
            // TODO: 实现附件统计功能
            return ApiResponse.success("统计功能待实现");
        } catch (Exception e) {
            return ApiResponse.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

}
