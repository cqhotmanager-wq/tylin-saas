package com.tylin.saas.system.domain.param.department;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "创建部门参数")
public class DepartmentCreateParam extends DepartmentParam {

}
