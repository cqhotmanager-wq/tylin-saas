package com.tylin.saas.system.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.tylin.data.entity.BaseNotUpdateDeleteEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;



/**
 * 系统日志实体类
 * 
 * <p>用于记录系统中的各种操作日志，包括用户操作、系统事件、访问记录和错误信息等。
 * 通过AOP切面自动记录带有@OperationLog注解的方法执行情况。</p>
 * 
 * <p>主要功能：</p>
 * <ul>
 *   <li>记录用户操作行为，包括增删改查等操作</li>
 *   <li>记录系统运行状态和异常信息</li>
 *   <li>记录API访问情况和性能数据</li>
 *   <li>提供审计追踪和问题排查能力</li>
 * </ul>
 * 
 * <p>使用示例：</p>
 * <pre>{@code
 * @OperationLog(
 *     module = "用户管理",
 *     operation = "CREATE", 
 *     description = "创建新用户"
 * )
 * public User createUser(@RequestBody User user) {
 *     return userService.createUser(user);
 * }
 * }</pre>
 * 
 * @author reagan
 * @since 2025-01-27
 * @see com.tylin.saas.sdk.log.annotation.OperationLog
 * @see com.tylin.saas.sdk.log.aspect.OperationLogAspect
 */
@Schema(description = "系统日志实体")
@Getter
@Setter
@TableName("sys_log")
public class Log extends BaseNotUpdateDeleteEntity {

    private static final long serialVersionUID = 1L;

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
}
