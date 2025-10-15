package com.tylin.saas.storage.domain.result.attachment;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 附件详情结果
 * </p>
 *
 * @author reagan
 * @since 2025-01-27
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "附件详情结果")
public class AttachmentDetailResult extends AttachmentResult {

    private static final long serialVersionUID = 1L;

    @Schema(description = "文件大小格式化显示", example = "1.0 MB")
    private String fileSizeFormatted;

    @Schema(description = "文件类型分类", example = "document")
    private String fileTypeCategory;

    @Schema(description = "是否可预览", example = "true")
    private Boolean canPreview;

    @Schema(description = "预览URL", example = "https://example.com/preview/document.pdf")
    private String previewUrl;

}
