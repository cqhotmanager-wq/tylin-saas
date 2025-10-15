package com.tylin.saas.system.domain.param.user;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "用户查询参数")
public class UserQueryParam   {

    @Schema(description = "用户名", example = "zhangsan")
    private String username;

    @Schema(description = "真实姓名", example = "张三")
    private String realName;

    @Schema(description = "邮箱", example = "zhangsan@example.com")
    private String email;

    @Schema(description = "手机号", example = "13800138000")
    private String phone;

    @Schema(description = "状态：0-禁用，1-正常", example = "1")
    private Integer status;

    @Schema(description = "部门ID", example = "1001")
    private Long deptId;

    @Schema(description = "创建时间开始", example = "2024-01-01")
    private String createTimeStart;

    @Schema(description = "创建时间结束", example = "2024-12-31")
    private String createTimeEnd;
}