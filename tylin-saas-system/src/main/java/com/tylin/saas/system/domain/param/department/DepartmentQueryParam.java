package com.tylin.saas.system.domain.param.department;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

@Data
@Schema(description = "部门查询参数")
public class DepartmentQueryParam implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "部门名称", example = "技术部")
    private String departmentName;

    @Schema(description = "部门编码", example = "TECH")
    private String departmentCode;

    @Schema(description = "部门类型(1:公司 2:部门 3:小组 4:岗位)", example = "2")
    private Integer departmentType;

    @Schema(description = "父部门ID", example = "1")
    private Long parentId;

    @Schema(description = "状态(0:停用 1:启用)", example = "1")
    private Integer status;

    @Schema(description = "创建时间开始", example = "2024-01-01 00:00:00")
    private String createTimeStart;

    @Schema(description = "创建时间结束", example = "2024-12-31 23:59:59")
    private String createTimeEnd;
}
