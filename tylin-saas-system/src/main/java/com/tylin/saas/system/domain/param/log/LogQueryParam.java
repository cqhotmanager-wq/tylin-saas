package com.tylin.saas.system.domain.param.log;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 日志查询参数
 *
 * @author reagan
 * @since 2025-01-27
 */
@Schema(description = "日志查询参数")
@Getter
@Setter
public class LogQueryParam {

    /**
     * 日志类型
     */
    @Schema(description = "日志类型", example = "OPERATION", allowableValues = {"OPERATION", "SYSTEM", "ACCESS", "ERROR"})
    private String logType;

    /**
     * 模块名称
     */
    @Schema(description = "模块名称", example = "用户管理")
    private String module;

    /**
     * 操作类型
     */
    @Schema(description = "操作类型", example = "CREATE", allowableValues = {"CREATE", "UPDATE", "DELETE", "SELECT", "LOGIN", "LOGOUT"})
    private String operation;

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
     * 操作状态
     */
    @Schema(description = "操作状态", example = "SUCCESS", allowableValues = {"SUCCESS", "FAILURE"})
    private String status;

    /**
     * 请求IP地址
     */
    @Schema(description = "请求IP地址", example = "192.168.1.100")
    private String ip;

    /**
     * 开始时间
     */
    @Schema(description = "开始时间", example = "2025-01-27T00:00:00")
    private LocalDateTime startTime;

    /**
     * 结束时间
     */
    @Schema(description = "结束时间", example = "2025-01-27T23:59:59")
    private LocalDateTime endTime;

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
     * 页码
     */
    @Schema(description = "页码", example = "1")
    private Long pageNum = 1L;

    /**
     * 每页大小
     */
    @Schema(description = "每页大小", example = "10")
    private Long pageSize = 10L;
}
