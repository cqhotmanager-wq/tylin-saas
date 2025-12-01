package com.tylin.saas.system.domain.entity;


import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Table;
import com.tylin.data.entity.BaseNotUpdateDeleteEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * <p>
 * 用户角色关联表
 * </p>
 *
 * @author reagan
 * @since 2025-09-12
 */
@Getter
@Setter
@Table("sys_user_role")
@Schema(description = "用户角色关联表")
public class UserRole extends BaseNotUpdateDeleteEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "用户ID")
    @Column("user_id")
    private Long userId;

    @Schema(description = "角色ID")
    @Column("role_id")
    private Long roleId;

}
