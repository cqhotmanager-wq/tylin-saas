package com.tylin.saas.system.domain.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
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
@TableName("sys_notice")
@Schema(description = "系统公告表")
public class Notice extends BaseNotUpdateEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "公告标题")
    @TableField("title")
    private String title;

    @Schema(description = "公告内容")
    @TableField("content")
    private String content;

    @Schema(description = "公告类型：system-系统公告,alert-预警公告,warning-警告公告,info-信息公告")
    @TableField("type")
    private String type;

    @Schema(description = "公告级别：0-普通,1-重要,2-紧急")
    @TableField("level")
    private Integer level;

    @Schema(description = "发送人")
    @TableField("sender")
    private String sender;

    @Schema(description = "公告状态：0-草稿,1-已发布")
    @TableField("status")
    private Integer status;

    @Schema(description = "范围类型(1:全部 2:按角色 3:按组织架构 4:指定用户)")
    @TableField("scope_type")
    private Integer scopeType;

    @Schema(description = "范围code集合(JSON格式存储多个code)")
    @TableField("scope_codes")
    private String scopeCodes;

}
