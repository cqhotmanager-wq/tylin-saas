package com.tylin.saas.system.domain.result.user;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "用户简单结果")
public class UserSimpleResult extends UserResult {

    @Schema(description = "部门名称", example = "技术部")
    private String deptName;

    @Schema(description = "角色名称", example = "管理员")
    private String roleName;
}