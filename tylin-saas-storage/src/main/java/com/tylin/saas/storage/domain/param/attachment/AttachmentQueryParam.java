package com.tylin.saas.storage.domain.param.attachment;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 附件查询参数
 * </p>
 *
 * @author reagan
 * @since 2025-01-27
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "附件查询参数")
public class AttachmentQueryParam extends AttachmentParam {

    @Schema(description = "创建时间开始", example = "2025-01-01 00:00:00")
    private String createTimeStart;

    @Schema(description = "创建时间结束", example = "2025-01-31 23:59:59")
    private String createTimeEnd;

    @Schema(description = "文件大小最小值（字节）", example = "1024")
    private Long fileSizeMin;

    @Schema(description = "文件大小最大值（字节）", example = "10485760")
    private Long fileSizeMax;

}
