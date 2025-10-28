package com.tylin.saas.system.domain.result.permission;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "权限详情结果")
public class PermissionDetailResult extends PermissionResult {

    @Schema(description = "子权限列表")
    private List<PermissionResult> children;

    @Schema(description = "父权限名称", example = "系统管理")
    private String parentName;

    @Schema(description = "创建人", example = "admin")
    private String createdBy;

    @Schema(description = "更新人", example = "admin")
    private String updatedBy;
}
