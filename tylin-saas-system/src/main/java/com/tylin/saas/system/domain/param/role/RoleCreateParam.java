package com.tylin.saas.system.domain.param.role;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import jakarta.validation.constraints.NotNull;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "创建角色参数")
public class RoleCreateParam extends RoleParam {

    @Schema(description = "权限ID列表", example = "[1, 2, 3]")
    private Long[] permissionIds;
}
