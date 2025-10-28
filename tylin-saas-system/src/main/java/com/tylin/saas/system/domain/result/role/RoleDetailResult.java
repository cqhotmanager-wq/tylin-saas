package com.tylin.saas.system.domain.result.role;

import com.tylin.saas.system.domain.result.permission.PermissionSimpleResult;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "角色详情结果")
public class RoleDetailResult extends RoleResult {

    @Schema(description = "权限列表")
    private List<PermissionSimpleResult> permissions;

    @Schema(description = "创建人", example = "admin")
    private String createdBy;

    @Schema(description = "更新人", example = "admin")
    private String updatedBy;

    @Schema(description = "用户数量", example = "10")
    private Integer userCount;
}
