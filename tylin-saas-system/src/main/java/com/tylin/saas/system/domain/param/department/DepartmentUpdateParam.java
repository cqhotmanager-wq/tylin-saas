package com.tylin.saas.system.domain.param.department;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import jakarta.validation.constraints.NotNull;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "更新部门参数")
public class DepartmentUpdateParam extends DepartmentParam {

    @Schema(description = "部门ID", example = "1")
    @NotNull(message = "部门ID不能为空")
    private Long id;
}
