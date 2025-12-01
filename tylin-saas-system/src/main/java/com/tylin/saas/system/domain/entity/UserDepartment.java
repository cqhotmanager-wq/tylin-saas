package com.tylin.saas.system.domain.entity;


import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Table;
import com.tylin.data.entity.BaseNotDeleteEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * <p>
 * 用户部门关联表
 * </p>
 *
 * @author reagan
 * @since 2025-01-27
 */
@Getter
@Setter
@Table("sys_user_department")
@Schema(description = "用户部门关联表")
public class UserDepartment extends BaseNotDeleteEntity {

    private static final long serialVersionUID = 1L;


    @Schema(description = "用户ID")
    @Column("user_id")
    private Long userId;

    @Schema(description = "部门ID")
    @Column("department_id")
    private Long departmentId;

    @Schema(description = "是否主部门(0:否 1:是)")
    @Column("is_primary")
    private Integer isPrimary;

    @Schema(description = "在该部门的职位")
    @Column("position")
    private String position;

    @Schema(description = "在部门中的角色")
    @Column("role_in_department")
    private String roleInDepartment;

    @Schema(description = "关系状态(0:无效 1:有效)")
    @Column("status")
    private Integer status;

}
