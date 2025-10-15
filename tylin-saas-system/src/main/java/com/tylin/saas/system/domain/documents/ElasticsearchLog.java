package com.tylin.saas.system.domain.documents;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.tylin.elastic.annotation.ElasticsearchDocument;
import com.tylin.elastic.annotation.ElasticsearchId;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Elasticsearch 日志文档实体类
 * 
 * <p>用于在 Elasticsearch 中存储系统操作日志，提供高性能的日志查询和分析能力。
 * 支持全文搜索、时间范围查询、用户行为分析等功能。</p>
 * 
 * <p>主要特性：</p>
 * <ul>
 *   <li>支持全文搜索和精确匹配</li>
 *   <li>支持时间范围查询和聚合分析</li>
 *   <li>支持用户行为追踪和分析</li>
 *   <li>支持性能监控和慢查询分析</li>
 * </ul>
 * 
 * @author reagan
 * @since 2025-01-27
 */
@Data
@ElasticsearchDocument(
    indexName = "system_log",
    type = "_doc",
    createIndex = true,
    mapping = "{\"properties\":{\"id\":{\"type\":\"keyword\"},\"logType\":{\"type\":\"keyword\"},\"module\":{\"type\":\"text\",\"analyzer\":\"ik_max_word\",\"search_analyzer\":\"ik_smart\"},\"operation\":{\"type\":\"keyword\"},\"description\":{\"type\":\"text\",\"analyzer\":\"ik_max_word\",\"search_analyzer\":\"ik_smart\"},\"requestMethod\":{\"type\":\"keyword\"},\"requestUrl\":{\"type\":\"keyword\"},\"requestParams\":{\"type\":\"text\",\"index\":false},\"ip\":{\"type\":\"ip\"},\"userAgent\":{\"type\":\"text\",\"index\":false},\"executionTime\":{\"type\":\"long\"},\"status\":{\"type\":\"keyword\"},\"errorMsg\":{\"type\":\"text\",\"analyzer\":\"ik_max_word\",\"search_analyzer\":\"ik_smart\"},\"userId\":{\"type\":\"long\"},\"username\":{\"type\":\"keyword\"},\"className\":{\"type\":\"keyword\"},\"methodName\":{\"type\":\"keyword\"},\"createTime\":{\"type\":\"date\",\"format\":\"yyyy-MM-dd HH:mm:ss\"}}}"
)
@Schema(description = "Elasticsearch 日志文档实体")
public class ElasticsearchLog {

    /**
     * 日志ID
     */
    @ElasticsearchId
    @Schema(description = "日志ID")
    private String id;

    /**
     * 日志类型
     * 
     * <p>标识日志的分类，用于区分不同类型的日志记录：</p>
     * <ul>
     *   <li>OPERATION - 操作日志：记录用户的具体操作行为</li>
     *   <li>SYSTEM - 系统日志：记录系统运行状态和事件</li>
     *   <li>ACCESS - 访问日志：记录API访问和页面访问情况</li>
     *   <li>ERROR - 错误日志：记录系统异常和错误信息</li>
     * </ul>
     */
    @Schema(description = "日志类型", example = "OPERATION", allowableValues = {"OPERATION", "SYSTEM", "ACCESS", "ERROR"})
    private String logType;

    /**
     * 模块名称
     * 
     * <p>标识操作所属的业务模块，如：用户管理、角色管理、权限管理等。
     * 便于按模块进行日志分类和查询。</p>
     */
    @Schema(description = "模块名称", example = "用户管理")
    private String module;

    /**
     * 操作类型
     * 
     * <p>标识具体的操作类型，常用的操作类型包括：</p>
     * <ul>
     *   <li>CREATE - 创建操作</li>
     *   <li>UPDATE - 更新操作</li>
     *   <li>DELETE - 删除操作</li>
     *   <li>SELECT - 查询操作</li>
     *   <li>LOGIN - 登录操作</li>
     *   <li>LOGOUT - 登出操作</li>
     * </ul>
     */
    @Schema(description = "操作类型", example = "CREATE", allowableValues = {"CREATE", "UPDATE", "DELETE", "SELECT", "LOGIN", "LOGOUT"})
    private String operation;

    /**
     * 操作描述
     * 
     * <p>对操作内容的详细描述，提供更直观的操作说明。
     * 可以包含操作的具体内容、影响范围等信息。</p>
     */
    @Schema(description = "操作描述", example = "创建新用户")
    private String description;

    /**
     * HTTP请求方法
     * 
     * <p>记录HTTP请求的方法类型，如：GET、POST、PUT、DELETE等。
     * 用于分析API使用情况和请求模式。</p>
     */
    @Schema(description = "HTTP请求方法", example = "POST", allowableValues = {"GET", "POST", "PUT", "DELETE", "PATCH"})
    private String requestMethod;

    /**
     * 请求URL
     * 
     * <p>记录完整的请求URL地址，包括路径和查询参数。
     * 用于追踪具体的API调用和页面访问。</p>
     */
    @Schema(description = "请求URL", example = "/api/user/create")
    private String requestUrl;

    /**
     * 请求参数
     * 
     * <p>记录请求的参数信息，通常以JSON格式存储。
     * 包含请求体参数、查询参数等，便于问题排查和数据审计。</p>
     */
    @Schema(description = "请求参数", example = "{\"username\":\"admin\",\"email\":\"admin@example.com\"}")
    private String requestParams;

    /**
     * 客户端IP地址
     * 
     * <p>记录发起请求的客户端IP地址，支持多种代理情况下的真实IP获取。
     * 用于安全审计和访问分析。</p>
     */
    @Schema(description = "客户端IP地址", example = "192.168.1.100")
    private String ip;

    /**
     * 用户代理信息
     * 
     * <p>记录客户端的User-Agent信息，包含浏览器类型、版本、操作系统等信息。
     * 用于分析客户端环境和访问模式。</p>
     */
    @Schema(description = "用户代理信息", example = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
    private String userAgent;

    /**
     * 执行时间
     * 
     * <p>记录操作执行所消耗的时间，单位为毫秒。
     * 用于性能分析和优化，识别慢操作。</p>
     */
    @Schema(description = "执行时间(毫秒)", example = "150")
    private Long executionTime;

    /**
     * 操作状态
     * 
     * <p>标识操作执行的结果状态：</p>
     * <ul>
     *   <li>SUCCESS - 操作成功</li>
     *   <li>FAILURE - 操作失败</li>
     * </ul>
     */
    @Schema(description = "操作状态", example = "SUCCESS", allowableValues = {"SUCCESS", "FAILURE"})
    private String status;

    /**
     * 错误信息
     * 
     * <p>当操作失败时，记录具体的错误信息。
     * 包含异常类型、错误描述等，便于问题定位和解决。</p>
     */
    @Schema(description = "错误信息", example = "用户名已存在")
    private String errorMsg;

    /**
     * 操作用户ID
     * 
     * <p>记录执行操作的用户ID，用于用户行为追踪和审计。
     * 从Spring Security上下文中自动获取。</p>
     */
    @Schema(description = "操作用户ID", example = "1")
    private Long userId;

    /**
     * 操作用户名
     * 
     * <p>记录执行操作的用户名，便于日志查看和用户行为分析。
     * 从Spring Security上下文中自动获取。</p>
     */
    @Schema(description = "操作用户名", example = "admin")
    private String username;

    /**
     * 类名
     * 
     * <p>记录执行操作的Java类名，用于代码级别的操作追踪。
     * 通过反射自动获取。</p>
     */
    @Schema(description = "类名", example = "com.tylin.saas.system.controller.UserController")
    private String className;

    /**
     * 方法名
     * 
     * <p>记录执行操作的Java方法名，用于方法级别的操作追踪。
     * 通过反射自动获取。</p>
     */
    @Schema(description = "方法名", example = "createUser")
    private String methodName;

    /**
     * 创建时间
     * 
     * <p>记录日志创建的时间，用于时间范围查询和排序。
     * 格式：yyyy-MM-dd HH:mm:ss</p>
     */
    @Schema(description = "创建时间", example = "2025-01-27 10:30:00")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
