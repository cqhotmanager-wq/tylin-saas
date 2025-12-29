package com.tylin.saas.system.domain.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.tylin.data.entity.BaseFullEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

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
public class NoticeUser extends BaseFullEntity {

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
    private LocalDateTime readTime;
}