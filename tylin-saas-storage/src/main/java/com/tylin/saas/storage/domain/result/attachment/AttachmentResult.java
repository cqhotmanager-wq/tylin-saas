package com.tylin.saas.storage.domain.result.attachment;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 附件结果基类
 * </p>
 *
 * @author reagan
 * @since 2025-01-27
 */
@Data
@Schema(description = "附件结果基类")
public class AttachmentResult implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "附件ID", example = "1")
    private Long id;

    @Schema(description = "文件原始名称", example = "document.pdf")
    private String fileName;

    @Schema(description = "文件扩展名", example = "pdf")
    private String fileExt;

    @Schema(description = "文件大小（字节）", example = "1024000")
    private Long fileSize;

    @Schema(description = "文件MIME类型", example = "application/pdf")
    private String mimeType;

    @Schema(description = "存储服务提供商", example = "aliyun")
    private String storageProvider;

    @Schema(description = "OSS存储桶名称", example = "my-bucket")
    private String bucketName;

    @Schema(description = "对象存储路径", example = "uploads/2025/01/27/document.pdf")
    private String objectKey;

    @Schema(description = "文件完整访问URL", example = "https://example.com/uploads/document.pdf")
    private String fileUrl;

    @Schema(description = "业务类型", example = "article")
    private String bizType;

    @Schema(description = "业务主键ID", example = "1001")
    private Long bizId;

    @Schema(description = "是否公开可访问：1是，0否", example = "1")
    private Integer isPublic;

    @Schema(description = "创建人ID", example = "admin")
    private String createBy;

    @Schema(description = "创建时间", example = "2025-01-27 10:00:00")
    private LocalDateTime createTime;

    @Schema(description = "更新时间", example = "2025-01-27 10:00:00")
    private LocalDateTime updateTime;

}
