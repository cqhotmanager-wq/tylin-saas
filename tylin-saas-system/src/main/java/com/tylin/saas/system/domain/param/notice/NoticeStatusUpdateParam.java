package com.tylin.saas.system.domain.param.notice;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotNull;
import java.io.Serializable;

@Data
@Schema(description = "更新公告状态参数")
public class NoticeStatusUpdateParam implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "公告ID", example = "1", required = true)
    @NotNull(message = "公告ID不能为空")
    private Long id;

    @Schema(description = "状态：0-草稿,1-已发布", example = "1", required = true)
    @NotNull(message = "状态不能为空")
    private Integer status;
}

