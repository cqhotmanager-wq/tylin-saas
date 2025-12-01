package com.tylin.saas.system.domain.param.role;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import jakarta.validation.constraints.NotNull;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "更新角色参数")
public class RoleUpdateParam extends RoleParam {

    @Schema(description = "角色ID", example = "1")
    @NotNull(message = "角色ID不能为空")
    private Long id;

    @Schema(description = "权限ID列表", example = "[1, 2, 3]")
    private Long[] permissionIds;

    @Schema(description = "版本号（乐观锁）", example = "1")
    private Integer version;
}
