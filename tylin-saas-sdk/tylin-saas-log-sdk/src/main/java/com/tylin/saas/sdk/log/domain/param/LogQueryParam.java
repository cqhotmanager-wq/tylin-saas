package com.tylin.saas.sdk.log.domain.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 日志查询参数
 * 
 * <p>用于日志查询的请求参数，支持多种查询条件组合。</p>
 * 
 * @author reagan
 * @since 2025-01-27
 */
@Data
@Schema(description = "日志查询参数")
public class LogQueryParam {

    /**
     * 日志类型
     */
    @Schema(description = "日志类型", example = "OPERATION")
    private String logType;

    /**
     * 用户名
     */
    @Schema(description = "用户名", example = "admin")
    private String username;

    /**
     * 开始时间
     */
    @Schema(description = "开始时间", example = "2025-01-01 00:00:00")
    private LocalDateTime startTime;

    /**
     * 结束时间
     */
    @Schema(description = "结束时间", example = "2025-01-31 23:59:59")
    private LocalDateTime endTime;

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
     * 操作状态
     */
    @Schema(description = "操作状态", example = "SUCCESS")
    private String status;

    /**
     * IP地址
     */
    @Schema(description = "IP地址", example = "192.168.1.100")
    private String ip;
}
