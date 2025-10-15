package com.tylin.saas.system.domain.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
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
@TableName("sys_user_department")
@Schema(description = "用户部门关联表")
public class UserDepartment implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "关系ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "用户ID")
    @TableField("user_id")
    private Long userId;

    @Schema(description = "部门ID")
    @TableField("department_id")
    private Long departmentId;

    @Schema(description = "是否主部门(0:否 1:是)")
    @TableField("is_primary")
    private Integer isPrimary;

    @Schema(description = "在该部门的职位")
    @TableField("position")
    private String position;

    @Schema(description = "在部门中的角色")
    @TableField("role_in_department")
    private String roleInDepartment;

    @Schema(description = "关系状态(0:无效 1:有效)")
    @TableField("status")
    private Integer status;

    @Schema(description = "创建人ID")
    @TableField("create_by")
    private String createBy;

    @Schema(description = "创建时间")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @Schema(description = "最后更新人ID")
    @TableField("update_by")
    private String updateBy;

    @Schema(description = "更新时间")
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
