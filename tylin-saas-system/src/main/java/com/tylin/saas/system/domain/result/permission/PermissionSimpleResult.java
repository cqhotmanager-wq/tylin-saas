package com.tylin.saas.system.domain.result.permission;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

@Data
@Schema(description = "权限简单结果")
public class PermissionSimpleResult implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "权限ID", example = "1")
    private Long id;

    @Schema(description = "权限编码", example = "user:create")
    private String permCode;

    @Schema(description = "权限名称", example = "创建用户")
    private String permName;

    @Schema(description = "权限类型：1-菜单，2-按钮，3-API接口，4-数据", example = "1")
    private Integer type;
}
