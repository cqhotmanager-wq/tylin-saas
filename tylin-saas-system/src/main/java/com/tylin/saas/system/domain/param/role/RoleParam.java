package com.tylin.saas.system.domain.param.role;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;

@Data
@Schema(description = "角色参数基类")
public class RoleParam implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "角色编码", example = "ADMIN")
    @NotBlank(message = "角色编码不能为空")
    @Length(min = 2, max = 20, message = "角色编码长度必须在2-20个字符之间")
    private String roleCode;

    @Schema(description = "角色名称", example = "系统管理员")
    @NotBlank(message = "角色名称不能为空")
    @Length(max = 50, message = "角色名称长度不能超过50个字符")
    private String roleName;

    @Schema(description = "角色描述", example = "拥有系统所有权限的管理员角色")
    @Length(max = 200, message = "角色描述长度不能超过200个字符")
    private String description;

    @Schema(description = "状态：0-禁用，1-正常", example = "1")
    @NotNull(message = "状态不能为空")
    private Integer status;
}
