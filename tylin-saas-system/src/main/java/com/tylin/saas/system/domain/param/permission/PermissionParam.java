package com.tylin.saas.system.domain.param.permission;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;

@Data
@Schema(description = "权限参数基类")
public class PermissionParam implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "权限编码", example = "user:create")
    @NotBlank(message = "权限编码不能为空")
    @Length(min = 2, max = 50, message = "权限编码长度必须在2-50个字符之间")
    private String permCode;

    @Schema(description = "权限名称", example = "创建用户")
    @NotBlank(message = "权限名称不能为空")
    @Length(max = 50, message = "权限名称长度不能超过50个字符")
    private String permName;

    @Schema(description = "所属模块", example = "用户管理")
    @Length(max = 50, message = "所属模块长度不能超过50个字符")
    private String module;

    @Schema(description = "权限类型：1-菜单，2-按钮", example = "1")
    @NotNull(message = "权限类型不能为空")
    private Integer type;

    @Schema(description = "父权限ID", example = "0")
    private Long parentId;

    @Schema(description = "菜单或路由路径", example = "/user")
    @Length(max = 200, message = "路径长度不能超过200个字符")
    private String path;

    @Schema(description = "菜单图标", example = "user")
    @Length(max = 50, message = "图标长度不能超过50个字符")
    private String icon;

    @Schema(description = "排序号", example = "1")
    private Integer sort;
}
