package com.tylin.saas.system.domain.param.notice;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "创建公告参数")
public class NoticeCreateParam extends NoticeParam {

    @Schema(description = "状态：0-草稿,1-已发布", example = "0")
    private Integer status = 0;
}
