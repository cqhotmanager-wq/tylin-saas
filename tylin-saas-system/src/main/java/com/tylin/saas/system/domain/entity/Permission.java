package com.tylin.saas.system.domain.entity;


import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.tylin.data.entity.BaseFullEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * <p>
 * 系统权限表
 * </p>
 *
 * @author reagan
 * @since 2025-09-12
 */
@Getter
@Setter
@TableName("sys_permission")
@Schema(description = "系统权限表")
public class Permission extends BaseFullEntity {

    private static final long serialVersionUID = 1L;


    @Schema(description = "权限编码（唯一，英文，如：user:create, order:query）")
    @TableField("perm_code")
    private String permCode;

    @Schema(description = "权限名称（中文显示，如：创建用户）")
    @TableField("perm_name")
    private String permName;

    @Schema(description = "所属模块（如：用户管理、订单管理）")
    @TableField("module")
    private String module;

    @Schema(description = "权限类型（1:菜单，2:按钮）")
    @TableField("type")
    private Integer type;

    @Schema(description = "父权限ID（用于构建菜单树）")
    @TableField("parent_id")
    private Long parentId;

    @Schema(description = "菜单或路由路径")
    @TableField("path")
    private String path;

    @Schema(description = "菜单图标")
    @TableField("icon")
    private String icon;

    @Schema(description = "排序号")
    @TableField("sort")
    private Integer sort;

}
