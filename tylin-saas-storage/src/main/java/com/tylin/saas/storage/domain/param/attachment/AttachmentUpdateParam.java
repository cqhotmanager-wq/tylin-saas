package com.tylin.saas.storage.domain.param.attachment;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import jakarta.validation.constraints.NotNull;

/**
 * <p>
 * 附件更新参数
 * </p>
 *
 * @author reagan
 * @since 2025-01-27
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "附件更新参数")
public class AttachmentUpdateParam extends AttachmentParam {

    @Schema(description = "附件ID", example = "1")
    @NotNull(message = "附件ID不能为空")
    private Long id;

}
