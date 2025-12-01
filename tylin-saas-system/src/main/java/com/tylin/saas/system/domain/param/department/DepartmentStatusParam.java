package com.tylin.saas.system.domain.param.department;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotNull;
import java.io.Serializable;

@Data
@Schema(description = "部门状态参数")
public class DepartmentStatusParam implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "部门ID", example = "1")
    @NotNull(message = "部门ID不能为空")
    private Long id;

    @Schema(description = "状态(0:停用 1:启用)", example = "1")
    @NotNull(message = "状态不能为空")
    private Integer status;
}
