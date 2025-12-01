package com.tylin.saas.system.domain.param.user;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.hibernate.validator.constraints.Length;

import jakarta.validation.constraints.NotBlank;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "创建用户参数")
public class UserCreateParam extends UserParam {

    @Schema(description = "密码", example = "password123")
    @NotBlank(message = "密码不能为空")
    @Length(min = 6, max = 20, message = "密码长度必须在6-20个字符之间")
    private String password;

    @Schema(description = "确认密码", example = "password123")
    @NotBlank(message = "确认密码不能为空")
    private String confirmPassword;

    @Schema(description = "角色ID列表", example = "[1, 2]")
    private Long[] roleIds;

    @Schema(description = "部门ID", example = "1001")
    private Long departmentId;
}