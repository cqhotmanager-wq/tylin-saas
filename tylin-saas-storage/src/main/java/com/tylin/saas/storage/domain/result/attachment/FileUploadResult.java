package com.tylin.saas.storage.domain.result.attachment;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * <p>
 * 文件上传结果
 * </p>
 *
 * @author reagan
 * @since 2025-01-27
 */
@Data
@Schema(description = "文件上传结果")
public class FileUploadResult implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "附件ID", example = "1")
    private Long attachmentId;

    @Schema(description = "文件原始名称", example = "document.pdf")
    private String fileName;

    @Schema(description = "文件大小（字节）", example = "1024000")
    private Long fileSize;

    @Schema(description = "文件MIME类型", example = "application/pdf")
    private String mimeType;

    @Schema(description = "文件完整访问URL", example = "https://example.com/uploads/document.pdf")
    private String fileUrl;

    @Schema(description = "对象存储路径", example = "uploads/2025/01/27/document.pdf")
    private String objectKey;

    @Schema(description = "上传是否成功", example = "true")
    private Boolean success;

    @Schema(description = "错误信息", example = "文件格式不支持")
    private String errorMessage;

}
