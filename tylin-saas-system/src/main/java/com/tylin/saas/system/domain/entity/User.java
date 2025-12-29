package com.tylin.saas.system.domain.entity;


import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.tylin.data.entity.BaseFullEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * <p>
 * 系统用户表
 * </p>
 *
 * @author reagan
 * @since 2025-09-12
 */
@Getter
@Setter
@TableName("sys_user")
@Schema(description = "系统用户表")
public class User extends BaseFullEntity {

    private static final long serialVersionUID = 1L;


    @Schema(description = "用户名（用于登录）")
    @TableField("username")
    private String username;

    @Schema(description = "密码（加密存储）")
    @Column("password")
    private String password;

    @Schema(description = "真实姓名")
    @Column("real_name")
    private String realName;

    @Schema(description = "邮箱")
    @Column("email")
    private String email;

    @Schema(description = "手机号")
    @Column("phone")
    private String phone;

    @Schema(description = "头像URL")
    @Column("avatar")
    private String avatar;

    @Schema(description = "状态（0:禁用，1:正常）")
    @Column("status")
    private Integer status;

    @Schema(description = "最后登录时间")
    @Column("last_login")
    private LocalDateTime lastLogin;

    @Schema(description = "部门ID")
    @Column("department_id")
    private Long departmentId;


}
