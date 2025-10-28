package com.tylin.saas.sdk.log.domain.result;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 日志查询结果
 * 
 * <p>用于返回日志查询的结果数据。</p>
 * 
 * @author reagan
 * @since 2025-01-27
 */
@Data
@Schema(description = "日志查询结果")
public class LogResult {

    /**
     * 日志ID
     */
    @Schema(description = "日志ID", example = "1")
    private Object id;

    /**
     * 日志类型
     */
    @Schema(description = "日志类型", example = "OPERATION")
    private String logType;

    /**
     * 模块名称
     */
    @Schema(description = "模块名称", example = "用户管理")
    private String module;

    /**
     * 操作类型
     */
    @Schema(description = "操作类型", example = "CREATE")
    private String operation;

    /**
     * 操作描述
     */
    @Schema(description = "操作描述", example = "创建新用户")
    private String description;

    /**
     * HTTP请求方法
     */
    @Schema(description = "HTTP请求方法", example = "POST")
    private String requestMethod;

    /**
     * 请求URL
     */
    @Schema(description = "请求URL", example = "/api/user/create")
    private String requestUrl;

    /**
     * 请求参数
     */
    @Schema(description = "请求参数", example = "{\"username\":\"admin\"}")
    private String requestParams;

    /**
     * 客户端IP地址
     */
    @Schema(description = "客户端IP地址", example = "192.168.1.100")
    private String ip;

    /**
     * 用户代理信息
     */
    @Schema(description = "用户代理信息", example = "Mozilla/5.0...")
    private String userAgent;

    /**
     * 执行时间
     */
    @Schema(description = "执行时间(毫秒)", example = "150")
    private Long executionTime;

    /**
     * 操作状态
     */
    @Schema(description = "操作状态", example = "SUCCESS")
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
    @Schema(description = "创建时间", example = "2025-01-27 10:30:00")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime CreatedAt;
}
