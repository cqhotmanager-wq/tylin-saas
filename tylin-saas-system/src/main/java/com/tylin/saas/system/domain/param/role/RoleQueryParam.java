package com.tylin.saas.system.domain.param.role;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "角色查询参数")
public class RoleQueryParam {

    @Schema(description = "角色编码", example = "ADMIN")
    private String roleCode;

    @Schema(description = "角色名称", example = "系统管理员")
    private String roleName;

    @Schema(description = "状态：0-禁用，1-正常", example = "1")
    private Integer status;

    @Schema(description = "创建时间开始", example = "2024-01-01")
    private String createTimeStart;

    @Schema(description = "创建时间结束", example = "2024-12-31")
    private String createTimeEnd;
}
