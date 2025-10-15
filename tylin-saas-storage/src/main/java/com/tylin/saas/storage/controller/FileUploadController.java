package com.tylin.saas.storage.controller;

import com.tylin.common.constant.HttpStatus;
import com.tylin.common.response.ApiResponse;
import com.tylin.saas.sdk.log.annotation.OperationLog;
import com.tylin.saas.storage.config.OssConfigProperties;
import com.tylin.saas.storage.domain.param.attachment.FileUploadParam;
import com.tylin.saas.storage.domain.result.attachment.FileUploadResult;
import com.tylin.saas.storage.service.AttachmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotNull;

/**
 * <p>
 * 文件上传 前端控制器
 * </p>
 *
 * @author reagan
 * @since 2025-01-27
 */
@Tag(name = "文件上传", description = "文件上传相关接口")
@RestController
@RequestMapping("/upload")
@Validated
public class FileUploadController {

    @Autowired
    private AttachmentService attachmentService;

    @Autowired
    private OssConfigProperties ossConfigProperties;

    @Operation(summary = "上传单个文件", description = "上传单个文件到存储服务")
    @PostMapping("/single/file")
    //@PreAuthorize("hasAuthority('upload:single')")
    @OperationLog(module = "文件上传", operation = "CREATE", description = "上传单个文件", recordParams = false, recordExecutionTime = true)
    public ApiResponse<FileUploadResult> uploadSingleFile(
            @Parameter(description = "上传的文件", required = true)
            @RequestParam("file") @NotNull(message = "文件不能为空") MultipartFile file,
            @Parameter(description = "业务类型", required = true)
            @RequestParam("bizType") @NotNull(message = "业务类型不能为空") String bizType,
            @Parameter(description = "业务主键ID")
            @RequestParam(value = "bizId", required = false) Long bizId,
            @Parameter(description = "是否公开可访问：1是，0否")
            @RequestParam(value = "isPublic", defaultValue = "1") Integer isPublic) {
        try {
            FileUploadParam param = new FileUploadParam();
            param.setBizType(bizType);
            param.setBizId(bizId);
            param.setIsPublic(isPublic);
            param.setStorageProvider(ossConfigProperties.getStorageProvider());
            param.setBucketName(ossConfigProperties.getBucketName());

            FileUploadResult result = attachmentService.uploadFile(file, param);
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Operation(summary = "上传多个文件", description = "批量上传多个文件到存储服务")
    @PostMapping("/multiple/file")
    //@PreAuthorize("hasAuthority('upload:multiple')")
    @OperationLog(module = "文件上传", operation = "CREATE", description = "批量上传多个文件", recordParams = false, recordExecutionTime = true)
    public ApiResponse<FileUploadResult[]> uploadMultipleFiles(
            @Parameter(description = "上传的文件列表", required = true)
            @RequestParam("files") @NotNull(message = "文件列表不能为空") MultipartFile[] files,
            @Parameter(description = "业务类型", required = true)
            @RequestParam("bizType") @NotNull(message = "业务类型不能为空") String bizType,
            @Parameter(description = "业务主键ID")
            @RequestParam(value = "bizId", required = false) Long bizId,
            @Parameter(description = "是否公开可访问：1是，0否")
            @RequestParam(value = "isPublic", defaultValue = "1") Integer isPublic) {
        try {
            FileUploadParam param = new FileUploadParam();
            param.setBizType(bizType);
            param.setBizId(bizId);
            param.setIsPublic(isPublic);
            param.setStorageProvider(ossConfigProperties.getStorageProvider());
            param.setBucketName(ossConfigProperties.getBucketName());

            FileUploadResult[] results = new FileUploadResult[files.length];
            for (int i = 0; i < files.length; i++) {
                results[i] = attachmentService.uploadFile(files[i], param);
            }
            return ApiResponse.success(results);
        } catch (Exception e) {
            return ApiResponse.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Operation(summary = "上传头像", description = "上传用户头像")
    @PostMapping("/avatar")
    //@PreAuthorize("hasAuthority('upload:avatar')")
    @OperationLog(module = "文件上传", operation = "CREATE", description = "上传用户头像", recordParams = false, recordExecutionTime = true)
    public ApiResponse<FileUploadResult> uploadAvatar(
            @Parameter(description = "头像文件", required = true)
            @RequestParam("file") @NotNull(message = "文件不能为空") MultipartFile file,
            @Parameter(description = "用户ID")
            @RequestParam(value = "userId", required = false) Long userId) {
        try {
            FileUploadParam param = new FileUploadParam();
            param.setBizType("user_avatar");
            param.setBizId(userId);
            param.setIsPublic(1);
            param.setStorageProvider(ossConfigProperties.getStorageProvider());
            param.setBucketName(ossConfigProperties.getBucketName());

            FileUploadResult result = attachmentService.uploadFile(file, param);
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Operation(summary = "上传文档", description = "上传文档文件")
    @PostMapping("/document")
    //@PreAuthorize("hasAuthority('upload:document')")
    @OperationLog(module = "文件上传", operation = "CREATE", description = "上传文档文件", recordParams = false, recordExecutionTime = true)
    public ApiResponse<FileUploadResult> uploadDocument(
            @Parameter(description = "文档文件", required = true)
            @RequestParam("file") @NotNull(message = "文件不能为空") MultipartFile file,
            @Parameter(description = "业务类型", required = true)
            @RequestParam("bizType") @NotNull(message = "业务类型不能为空") String bizType,
            @Parameter(description = "业务主键ID")
            @RequestParam(value = "bizId", required = false) Long bizId) {
        try {
            FileUploadParam param = new FileUploadParam();
            param.setBizType(bizType);
            param.setBizId(bizId);
            param.setIsPublic(0); // 文档默认不公开
            param.setStorageProvider(ossConfigProperties.getStorageProvider());
            param.setBucketName(ossConfigProperties.getBucketName());

            FileUploadResult result = attachmentService.uploadFile(file, param);
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Operation(summary = "获取文件下载URL", description = "获取文件的下载链接")
    @GetMapping("/download-url/{id}")
    //@PreAuthorize("hasAuthority('upload:download')")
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
    //@PreAuthorize("hasAuthority('upload:preview')")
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

}
