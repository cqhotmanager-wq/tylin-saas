package com.tylin.saas.system.domain.entity;

import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Table;
import com.tylin.data.entity.BaseFullEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * <p>
 * 组织架构表
 * </p>
 *
 * @author reagan
 * @since 2025-01-27
 */
@Getter
@Setter
@Table("sys_departments")
@Schema(description = "组织架构表")
public class Department extends BaseFullEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "父部门ID")
    @Column("parent_id")
    private Long parentId;

    @Schema(description = "部门名称")
    @Column("department_name")
    private String departmentName;

    @Schema(description = "部门编码")
    @Column("department_code")
    private String departmentCode;

    @Schema(description = "部门类型(1:公司 2:部门 3:小组 4:岗位)")
    @Column("department_type")
    private Integer departmentType;

    @Schema(description = "部门负责人ID")
    @Column("manager_id")
    private Long managerId;

    @Schema(description = "排序")
    @Column("sort_order")
    private Integer sortOrder;

    @Schema(description = "层级")
    @Column("level")
    private Integer level;

    @Schema(description = "完整路径")
    @Column("full_path")
    private String fullPath;

    @Schema(description = "状态(0:停用 1:启用)")
    @Column("status")
    private Integer status;

    @Schema(description = "部门描述")
    @Column("description")
    private String description;

}
