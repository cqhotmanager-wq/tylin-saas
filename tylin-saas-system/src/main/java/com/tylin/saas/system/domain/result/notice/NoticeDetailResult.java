package com.tylin.saas.system.domain.result.notice;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "公告详情结果")
public class NoticeDetailResult extends NoticeResult {

    @Schema(description = "接收用户数量", example = "5")
    private Integer receiverCount;

    @Schema(description = "创建人", example = "admin")
    private String createdBy;

    @Schema(description = "更新人", example = "admin")
    private String updatedBy;

    @Schema(description = "逻辑删除标记：0-未删除,1-已删除", example = "0")
    private Integer Deleted;
}
