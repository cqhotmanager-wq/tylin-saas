package com.tylin.saas.storage.domain.param.attachment;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;

/**
 * <p>
 * 文件上传参数
 * </p>
 *
 * @author reagan
 * @since 2025-01-27
 */
@Data
@Schema(description = "文件上传参数")
public class FileUploadParam {

    @Schema(description = "业务类型", example = "article")
    @NotBlank(message = "业务类型不能为空")
    private String bizType;

    @Schema(description = "业务主键ID", example = "1001")
    private Long bizId;

    @Schema(description = "是否公开可访问：1是，0否", example = "1")
    private Integer isPublic;

    @Schema(description = "存储服务提供商", example = "aliyun")
    private String storageProvider;

    @Schema(description = "OSS存储桶名称", example = "my-bucket")
    private String bucketName;

}
