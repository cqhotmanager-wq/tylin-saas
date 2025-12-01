package com.tylin.saas.system.domain.param.permission;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import jakarta.validation.constraints.NotNull;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "更新权限参数")
public class PermissionUpdateParam extends PermissionParam {

    @Schema(description = "权限ID", example = "1")
    @NotNull(message = "权限ID不能为空")
    private Long id;

    @Schema(description = "版本号（乐观锁）", example = "1")
    private Integer version;
}
