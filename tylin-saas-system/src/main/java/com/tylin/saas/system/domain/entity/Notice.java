package com.tylin.saas.system.domain.entity;

import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Table;
import com.tylin.data.entity.BaseNotUpdateEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * <p>
 * 系统公告表
 * </p>
 *
 * @author reagan
 * @since 2025-09-12
 */
@Getter
@Setter
@Table("sys_notice")
@Schema(description = "系统公告表")
public class Notice extends BaseNotUpdateEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "公告标题")
    @Column("title")
    private String title;

    @Schema(description = "公告内容")
    @Column("content")
    private String content;

    @Schema(description = "公告类型：system-系统公告,alert-预警公告,warning-警告公告,info-信息公告")
    @Column("type")
    private String type;

    @Schema(description = "公告级别：0-普通,1-重要,2-紧急")
    @Column("level")
    private Integer level;

    @Schema(description = "发送人")
    @Column("sender")
    private String sender;

    @Schema(description = "公告状态：0-草稿,1-已发布")
    @Column("status")
    private Integer status;

    @Schema(description = "范围类型(1:全部 2:按角色 3:按组织架构 4:指定用户)")
    @Column("scope_type")
    private Integer scopeType;

    @Schema(description = "范围code集合(JSON格式存储多个code)")
    @Column("scope_codes")
    private String scopeCodes;

}
