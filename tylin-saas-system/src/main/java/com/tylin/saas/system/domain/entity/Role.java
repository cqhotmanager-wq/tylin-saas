package com.tylin.saas.system.domain.entity;


import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Table;
import com.tylin.data.entity.BaseFullEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * <p>
 * 系统角色表
 * </p>
 *
 * @author reagan
 * @since 2025-09-12
 */
@Getter
@Setter
@Table("sys_role")
@Schema(description = "系统角色表")
public class Role extends BaseFullEntity {

    private static final long serialVersionUID = 1L;


    @Schema(description = "角色编码（唯一，英文，如：ADMIN, USER）")
    @Column("role_code")
    private String roleCode;

    @Schema(description = "角色名称（中文显示，如：系统管理员）")
    @Column("role_name")
    private String roleName;

    @Schema(description = "角色描述")
    @Column("description")
    private String description;

    @Schema(description = "状态（0:禁用，1:正常）")
    @Column("status")
    private Integer status;

}
