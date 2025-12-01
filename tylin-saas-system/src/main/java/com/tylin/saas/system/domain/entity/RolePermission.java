package com.tylin.saas.system.domain.entity;


import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Table;
import com.tylin.data.entity.BaseNotUpdateDeleteEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * <p>
 * 角色权限关联表
 * </p>
 *
 * @author reagan
 * @since 2025-09-12
 */
@Getter
@Setter
@Table("sys_role_permission")
@Schema(description = "角色权限关联表")
public class RolePermission extends BaseNotUpdateDeleteEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "角色ID")
    @Column("role_id")
    private Long roleId;

    @Schema(description = "权限ID")
    @Column("permission_id")
    private Long permissionId;

}
