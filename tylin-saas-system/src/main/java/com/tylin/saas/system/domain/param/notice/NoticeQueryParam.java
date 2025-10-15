package com.tylin.saas.system.domain.param.notice;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "公告查询参数")
public class NoticeQueryParam {

    @Schema(description = "公告标题", example = "系统维护")
    private String title;

    @Schema(description = "公告类型：system-系统公告,alert-预警公告,warning-警告公告,info-信息公告", example = "system")
    private String type;

    @Schema(description = "公告级别：0-普通,1-重要,2-紧急", example = "1")
    private Integer level;

    @Schema(description = "发送人", example = "admin")
    private String sender;

    @Schema(description = "状态：0-草稿,1-已发布,2-已删除", example = "1")
    private Integer status;

    @Schema(description = "创建时间开始", example = "2024-01-01")
    private String createTimeStart;

    @Schema(description = "创建时间结束", example = "2024-12-31")
    private String createTimeEnd;
}
