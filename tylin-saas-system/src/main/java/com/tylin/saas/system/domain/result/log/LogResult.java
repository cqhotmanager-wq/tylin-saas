package com.tylin.saas.system.domain.result.log;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 日志查询结果
 *
 * @author reagan
 * @since 2025-01-27
 */
@Schema(description = "日志查询结果")
@Getter
@Setter
public class LogResult {

    /**
     * 日志ID
     */
    @Schema(description = "日志ID", example = "1")
    private Long id;

    /**
     * 日志类型：OPERATION-操作日志, SYSTEM-系统日志, ACCESS-访问日志, ERROR-错误日志
     */
    @Schema(description = "日志类型", example = "OPERATION", allowableValues = {"OPERATION", "SYSTEM", "ACCESS", "ERROR"})
    private String logType;

    /**
     * 模块名称
     */
    @Schema(description = "模块名称", example = "用户管理")
    private String module;

    /**
     * 操作类型：CREATE, UPDATE, DELETE, SELECT等
     */
    @Schema(description = "操作类型", example = "CREATE", allowableValues = {"CREATE", "UPDATE", "DELETE", "SELECT", "LOGIN", "LOGOUT"})
    private String operation;

    /**
     * 操作描述
     */
    @Schema(description = "操作描述", example = "创建新用户")
    private String description;

    /**
     * 请求方法：GET, POST, PUT, DELETE
     */
    @Schema(description = "HTTP请求方法", example = "POST", allowableValues = {"GET", "POST", "PUT", "DELETE", "PATCH"})
    private String requestMethod;

    /**
     * 请求URL
     */
    @Schema(description = "请求URL", example = "/api/user/create")
    private String requestUrl;

    /**
     * 请求参数
     */
    @Schema(description = "请求参数", example = "{\"username\":\"admin\",\"email\":\"admin@example.com\"}")
    private String requestParams;

    /**
     * 请求IP地址
     */
    @Schema(description = "客户端IP地址", example = "192.168.1.100")
    private String ip;

    /**
     * 用户代理
     */
    @Schema(description = "用户代理信息", example = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
    private String userAgent;

    /**
     * 执行时间（毫秒）
     */
    @Schema(description = "执行时间(毫秒)", example = "150")
    private Long executionTime;

    /**
     * 操作状态：SUCCESS, FAILURE
     */
    @Schema(description = "操作状态", example = "SUCCESS", allowableValues = {"SUCCESS", "FAILURE"})
    private String status;

    /**
     * 错误信息
     */
    @Schema(description = "错误信息", example = "用户名已存在")
    private String errorMsg;

    /**
     * 操作用户ID
     */
    @Schema(description = "操作用户ID", example = "1")
    private Long userId;

    /**
     * 操作用户名
     */
    @Schema(description = "操作用户名", example = "admin")
    private String username;

    /**
     * 类名
     */
    @Schema(description = "类名", example = "com.tylin.saas.system.controller.UserController")
    private String className;

    /**
     * 方法名
     */
    @Schema(description = "方法名", example = "createUser")
    private String methodName;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间", example = "2025-01-27T10:30:00")
    private LocalDateTime createTime;
}
