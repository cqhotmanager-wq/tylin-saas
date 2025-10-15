package com.tylin.saas.system.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.tylin.data.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * <p>
 * 公告用户关联表
 * </p>
 *
 * @author reagan
 * @since 2025-09-12
 */
@Getter
@Setter
@TableName("sys_notice_user")
@Schema(description = "公告用户关联表")
public class NoticeUser extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "公告ID")
    @TableField("notice_id")
    private Long noticeId;

    @Schema(description = "用户ID")
    @TableField("user_id")
    private Long userId;

    @Schema(description = "阅读状态：0-未读,1-已读")
    @TableField("read_status")
    private Integer readStatus;

    @Schema(description = "阅读时间")
    @TableField("read_time")
    private java.time.LocalDateTime readTime;
}