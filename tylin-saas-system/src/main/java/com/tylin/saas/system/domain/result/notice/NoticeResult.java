package com.tylin.saas.system.domain.result.notice;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Schema(description = "公告结果基类")
public class NoticeResult implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "公告ID", example = "1")
    private Long id;

    @Schema(description = "公告标题", example = "系统维护通知")
    private String title;

    @Schema(description = "公告内容", example = "系统将于今晚24:00进行维护升级")
    private String content;

    @Schema(description = "公告类型：system-系统公告,alert-预警公告,warning-警告公告,info-信息公告", example = "system")
    private String type;

    @Schema(description = "公告级别：0-普通,1-重要,2-紧急", example = "1")
    private Integer level;

    @Schema(description = "发送人", example = "admin")
    private String sender;

    @Schema(description = "状态：0-草稿,1-已发布,2-已删除", example = "0")
    private Integer status;

    @Schema(description = "范围类型(1:全部 2:按角色 3:按组织架构 4:指定用户)", example = "1")
    private Integer scopeType;

    @Schema(description = "范围code集合(JSON格式存储多个code)", example = "[\"ADMIN\", \"MANAGER\"]")
    private String scopeCodes;

    @Schema(description = "创建时间", example = "2024-01-01 10:00:00")
    private LocalDateTime createTime;

    @Schema(description = "更新时间", example = "2024-01-01 10:00:00")
    private LocalDateTime updateTime;
}
