package com.tylin.saas.system.domain.param.permission;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "权限查询参数")
public class PermissionQueryParam {

    @Schema(description = "权限编码", example = "user:create")
    private String permCode;

    @Schema(description = "权限名称", example = "创建用户")
    private String permName;

    @Schema(description = "所属模块", example = "用户管理")
    private String module;

    @Schema(description = "权限类型：1-菜单，2-按钮", example = "1")
    private Integer type;

    @Schema(description = "父权限ID", example = "0")
    private Long parentId;

    @Schema(description = "创建时间开始", example = "2024-01-01")
    private String createTimeStart;

    @Schema(description = "创建时间结束", example = "2024-12-31")
    private String createTimeEnd;
}
