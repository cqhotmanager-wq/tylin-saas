package com.tylin.saas.system.domain.param.department;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;

@Data
@Schema(description = "部门参数基类")
public class DepartmentParam implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "父部门ID", example = "1")
    private Long parentId;

    @Schema(description = "部门名称", example = "技术部")
    @NotBlank(message = "部门名称不能为空")
    @Length(max = 100, message = "部门名称长度不能超过100个字符")
    private String departmentName;

    @Schema(description = "部门编码", example = "TECH")
    @NotBlank(message = "部门编码不能为空")
    @Length(max = 50, message = "部门编码长度不能超过50个字符")
    private String departmentCode;

    @Schema(description = "部门类型(1:公司 2:部门 3:小组 4:岗位)", example = "2")
    @NotNull(message = "部门类型不能为空")
    private Integer departmentType;

    @Schema(description = "部门负责人ID", example = "1001")
    private Long managerId;

    @Schema(description = "排序", example = "1")
    private Integer sortOrder;

    @Schema(description = "状态(0:停用 1:启用)", example = "1")
    private Integer status;

    @Schema(description = "部门描述", example = "负责技术研发工作")
    @Length(max = 500, message = "部门描述长度不能超过500个字符")
    private String description;
}
