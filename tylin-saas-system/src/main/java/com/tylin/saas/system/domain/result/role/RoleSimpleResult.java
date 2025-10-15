package com.tylin.saas.system.domain.result.role;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

@Data
@Schema(description = "角色简单结果")
public class RoleSimpleResult implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "角色ID", example = "1")
    private Long id;

    @Schema(description = "角色编码", example = "ADMIN")
    private String roleCode;

    @Schema(description = "角色名称", example = "系统管理员")
    private String roleName;
}
