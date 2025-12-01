package com.tylin.saas.system.domain.param.notice;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import jakarta.validation.constraints.NotNull;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "更新公告参数")
public class NoticeUpdateParam extends NoticeParam {

    @Schema(description = "公告ID", example = "1")
    @NotNull(message = "公告ID不能为空")
    private Long id;

    @Schema(description = "状态：0-草稿,1-已发布,2-已删除", example = "1")
    private Integer status;
}
