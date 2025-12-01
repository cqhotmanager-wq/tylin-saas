package com.tylin.saas.system.domain.entity;

import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Table;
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
@Table("sys_notice_user")
@Schema(description = "公告用户关联表")
public class NoticeUser extends BaseFullEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "公告ID")
    @Column("notice_id")
    private Long noticeId;

    @Schema(description = "用户ID")
    @Column("user_id")
    private Long userId;

    @Schema(description = "阅读状态：0-未读,1-已读")
    @Column("read_status")
    private Integer readStatus;

    @Schema(description = "阅读时间")
    @Column("read_time")
    private LocalDateTime readTime;
}