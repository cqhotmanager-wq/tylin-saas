package com.tylin.saas.system.domain.result.department;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

@Data
@Schema(description = "部门简单结果")
public class DepartmentSimpleResult implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "部门ID", example = "1")
    private Long id;

    @Schema(description = "部门名称", example = "技术部")
    private String departmentName;

    @Schema(description = "部门编码", example = "TECH")
    private String departmentCode;

    @Schema(description = "部门类型(1:公司 2:部门 3:小组 4:岗位)", example = "2")
    private Integer departmentType;

    @Schema(description = "父部门ID", example = "1")
    private Long parentId;
}
