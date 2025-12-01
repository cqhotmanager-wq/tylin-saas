package com.tylin.saas.storage.domain.param.attachment;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotNull;

/**
 * <p>
 * 附件状态修改参数
 * </p>
 *
 * @author reagan
 * @since 2025-01-27
 */
@Data
@Schema(description = "附件状态修改参数")
public class AttachmentStatusParam {

    @Schema(description = "附件ID", example = "1")
    @NotNull(message = "附件ID不能为空")
    private Long id;

    @Schema(description = "是否公开可访问：1是，0否", example = "1")
    @NotNull(message = "公开状态不能为空")
    private Integer isPublic;

}
