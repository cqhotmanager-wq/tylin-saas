package com.tylin.saas.sdk.log.annotation;

import java.lang.annotation.*;

/**
 * 操作日志注解
 * 
 * <p>用于标记需要记录操作日志的方法，配合 OperationLogAspect 切面使用。
 * 当方法执行时，会自动记录操作日志到配置的存储方式中。</p>
 * 
 * <p>使用示例：</p>
 * <pre>{@code
 * @OperationLog(
 *     module = "用户管理",
 *     operation = "CREATE", 
 *     description = "创建新用户",
 *     recordParams = true,
 *     recordResult = false,
 *     recordExecutionTime = true
 * )
 * public User createUser(@RequestBody User user) {
 *     return userService.createUser(user);
 * }
 * }</pre>
 * 
 * @author reagan
 * @since 2025-01-27
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface OperationLog {

    /**
     * 模块名称
     * 
     * <p>标识操作所属的业务模块，如：用户管理、角色管理、权限管理等。
     * 便于按模块进行日志分类和查询。</p>
     */
    String module() default "";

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
    String operation() default "";

    /**
     * 操作描述
     * 
     * <p>对操作内容的详细描述，提供更直观的操作说明。
     * 可以包含操作的具体内容、影响范围等信息。</p>
     */
    String description() default "";

    /**
     * 是否记录请求参数
     * 
     * <p>当设置为 true 时，会记录方法的请求参数。
     * 注意：敏感信息（如密码）会被自动过滤。</p>
     */
    boolean recordParams() default true;

    /**
     * 是否记录响应结果
     * 
     * <p>当设置为 true 时，会记录方法的返回结果。
     * 注意：大量数据或敏感信息建议设置为 false。</p>
     */
    boolean recordResult() default false;

    /**
     * 是否记录执行时间
     * 
     * <p>当设置为 true 时，会记录方法的执行时间，用于性能分析。</p>
     */
    boolean recordExecutionTime() default true;
}
