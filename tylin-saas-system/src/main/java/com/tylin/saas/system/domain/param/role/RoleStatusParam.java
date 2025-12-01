package com.tylin.saas.system.domain.param.role;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotNull;

@Data
@Schema(description = "更新角色状态")
public class RoleStatusParam {

    @Schema(description = "角色ID", example = "1")
    @NotNull(message = "角色ID不能为空")
    private Long id;

    @Schema(description = "状态：0-禁用，1-正常", example = "1")
    @NotNull(message = "状态不能为空")
    private Integer status;
}
