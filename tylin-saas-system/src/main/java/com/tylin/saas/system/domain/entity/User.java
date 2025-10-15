package com.tylin.saas.system.domain.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;

import com.tylin.data.entity.BaseEntity;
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
public class User extends BaseEntity {

    private static final long serialVersionUID = 1L;


    @Schema(description = "用户名（用于登录）")
    @TableField("username")
    private String username;

    @Schema(description = "密码（加密存储）")
    @TableField("password")
    private String password;

    @Schema(description = "真实姓名")
    @TableField("real_name")
    private String realName;

    @Schema(description = "邮箱")
    @TableField("email")
    private String email;

    @Schema(description = "手机号")
    @TableField("phone")
    private String phone;

    @Schema(description = "头像URL")
    @TableField("avatar")
    private String avatar;

    @Schema(description = "状态（0:禁用，1:正常）")
    @TableField("status")
    private Integer status;

    @Schema(description = "最后登录时间")
    @TableField("last_login")
    private LocalDateTime lastLogin;

    @Schema(description = "部门ID")
    @TableField("department_id")
    private Long departmentId;

    @Schema(description = "逻辑删除（0:未删除，1:已删除）")
    @TableField("is_deleted")
    @TableLogic
    private Integer isDeleted;

}
