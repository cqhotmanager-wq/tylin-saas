package com.tylin.saas.system.domain.result.department;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "部门结果基类")
public class DepartmentResult implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "部门ID", example = "1")
    private Long id;

    @Schema(description = "父部门ID", example = "1")
    private Long parentId;

    @Schema(description = "部门名称", example = "技术部")
    private String departmentName;

    @Schema(description = "部门编码", example = "TECH")
    private String departmentCode;

    @Schema(description = "部门类型(1:公司 2:部门 3:小组 4:岗位)", example = "2")
    private Integer departmentType;

    @Schema(description = "部门负责人ID", example = "1001")
    private Long managerId;

    @Schema(description = "排序", example = "1")
    private Integer sortOrder;

    @Schema(description = "层级", example = "2")
    private Integer level;

    @Schema(description = "完整路径", example = "/1/2/")
    private String fullPath;

    @Schema(description = "状态(0:停用 1:启用)", example = "1")
    private Integer status;

    @Schema(description = "部门描述", example = "负责技术研发工作")
    private String description;

    @Schema(description = "创建时间", example = "2024-01-01 10:00:00")
    private LocalDateTime createdAt;

    @Schema(description = "更新时间", example = "2024-01-01 10:00:00")
    private LocalDateTime updatedAt;

    @Schema(description = "子部门列表")
    private List<DepartmentResult> children;
}
