package com.tylin.saas.system.domain.param.user;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import jakarta.validation.constraints.NotNull;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "更新用户参数")
public class UserUpdateParam extends UserParam {

    @Schema(description = "用户ID", example = "1")
    @NotNull(message = "用户ID不能为空")
    private Long id;

    @Schema(description = "状态：0-禁用，1-正常", example = "1")
    private Integer status;

    @Schema(description = "部门ID", example = "1001")
    private Long departmentId;

    @Schema(description = "版本号（乐观锁）", example = "1")
    private Integer version;
}