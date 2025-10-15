package com.tylin.saas.system.domain.result.permission;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "权限结果基类")
public class PermissionResult implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "权限ID", example = "1")
    private Long id;

    @Schema(description = "权限编码", example = "user:create")
    private String permCode;

    @Schema(description = "权限名称", example = "创建用户")
    private String permName;

    @Schema(description = "所属模块", example = "用户管理")
    private String module;

    @Schema(description = "权限类型：1-菜单，2-按钮，3-API接口，4-数据", example = "1")
    private Integer type;

    @Schema(description = "父权限ID", example = "0")
    private Long parentId;

    @Schema(description = "菜单或路由路径", example = "/user")
    private String path;

    @Schema(description = "菜单图标", example = "user")
    private String icon;

    @Schema(description = "排序号", example = "1")
    private Integer sort;

    @Schema(description = "创建时间", example = "2024-01-01 10:00:00")
    private LocalDateTime createTime;

    @Schema(description = "更新时间", example = "2024-01-01 10:00:00")
    private LocalDateTime updateTime;

    @Schema(description = "子权限列表")
    private List<PermissionResult> children;
}
