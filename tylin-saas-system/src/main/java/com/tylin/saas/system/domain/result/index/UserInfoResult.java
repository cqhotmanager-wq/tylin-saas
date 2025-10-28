package com.tylin.saas.system.domain.result.index;

import com.tylin.saas.system.domain.result.permission.PermissionResult;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * <p>
 * 用户信息结果类 - 用于首页用户信息返回
 * </p>
 *
 * @author reagan
 * @since 2025-01-27
 */
@Data
@Schema(description = "用户信息结果")
public class UserInfoResult implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "用户ID", example = "1")
    private Long id;

    @Schema(description = "用户名", example = "admin")
    private String username;

    @Schema(description = "真实姓名", example = "管理员")
    private String realName;

    @Schema(description = "邮箱", example = "admin@example.com")
    private String email;

    @Schema(description = "手机号", example = "13800138000")
    private String phone;

    @Schema(description = "用户角色列表", example = "[\"ADMIN\", \"USER\"]")
    private List<String> roles;

    @Schema(description = "用户权限列表", example = "[\"user:add\", \"user:edit\"]")
    private List<String> permissions;

    @Schema(description = "菜单权限树")
    private List<PermissionResult> menuPermissions;
}
