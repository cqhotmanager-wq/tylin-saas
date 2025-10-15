package com.tylin.saas.system.domain.param.permission;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "创建权限参数")
public class PermissionCreateParam extends PermissionParam {
}
