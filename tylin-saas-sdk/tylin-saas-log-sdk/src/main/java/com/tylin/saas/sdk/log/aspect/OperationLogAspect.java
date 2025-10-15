package com.tylin.saas.sdk.log.aspect;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tylin.saas.sdk.log.annotation.OperationLog;
import com.tylin.saas.sdk.log.domain.Log;
import com.tylin.saas.sdk.log.service.UnifiedLogService;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.lang.reflect.Method;
import java.time.LocalDateTime;

/**
 * 操作日志切面
 * 
 * <p>拦截带有@OperationLog注解的方法，记录操作日志。
 * 支持记录请求参数、响应结果、执行时间等信息。</p>
 * 
 * <p>主要功能：</p>
 * <ul>
 *   <li>自动记录方法执行信息</li>
 *   <li>记录请求参数和响应结果</li>
 *   <li>记录执行时间和性能数据</li>
 *   <li>记录用户信息和IP地址</li>
 *   <li>异常处理和错误信息记录</li>
 * </ul>
 * 
 * @author reagan
 * @since 2025-01-27
 */
@Slf4j
@Aspect
@Component
public class OperationLogAspect {

    @Autowired
    private UnifiedLogService unifiedLogService;

    @Autowired
    private ObjectMapper objectMapper;

    @Around("@annotation(operationLog)")
    public Object around(ProceedingJoinPoint joinPoint, OperationLog operationLog) throws Throwable {
        long startTime = System.currentTimeMillis();
        
        // 获取请求信息
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        HttpServletRequest request = attributes != null ? attributes.getRequest() : null;
        
        // 获取方法信息
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        String className = method.getDeclaringClass().getName();
        String methodName = method.getName();
        
        // 创建日志对象
        Log logEntity = new Log();
        logEntity.setLogType("OPERATION");
        logEntity.setModule(operationLog.module());
        logEntity.setOperation(operationLog.operation());
        logEntity.setDescription(operationLog.description());
        logEntity.setClassName(className);
        logEntity.setMethodName(methodName);
        logEntity.setCreateTime(LocalDateTime.now());
        
        // 设置请求信息
        if (request != null) {
            logEntity.setRequestMethod(request.getMethod());
            logEntity.setRequestUrl(request.getRequestURL().toString());
            logEntity.setIp(getClientIpAddress(request));
            logEntity.setUserAgent(request.getHeader("User-Agent"));
            
            // 记录请求参数
            if (operationLog.recordParams()) {
                try {
                    Object[] args = joinPoint.getArgs();
                    if (args != null && args.length > 0) {
                        logEntity.setRequestParams(objectMapper.writeValueAsString(args));
                    }
                } catch (Exception e) {
                    log.warn("记录请求参数失败", e);
                }
            }
        }
        
        // 设置用户信息
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.isAuthenticated()) {
                Object principal = authentication.getPrincipal();
                if (principal instanceof org.springframework.security.core.userdetails.UserDetails) {
                    org.springframework.security.core.userdetails.UserDetails userDetails = 
                        (org.springframework.security.core.userdetails.UserDetails) principal;
                    logEntity.setUsername(userDetails.getUsername());
                }
            }
        } catch (Exception e) {
            log.warn("获取用户信息失败", e);
        }
        
        Object result = null;
        try {
            // 执行目标方法
            result = joinPoint.proceed();
            
            // 设置成功状态
            logEntity.setStatus("SUCCESS");
            
            // 记录响应结果
            if (operationLog.recordResult() && result != null) {
                try {
                    logEntity.setDescription(logEntity.getDescription() + " - 响应结果: " + objectMapper.writeValueAsString(result));
                } catch (Exception e) {
                    log.warn("记录响应结果失败", e);
                }
            }
            
        } catch (Throwable throwable) {
            // 设置失败状态
            logEntity.setStatus("FAILURE");
            logEntity.setErrorMsg(throwable.getMessage());
            throw throwable;
        } finally {
            // 记录执行时间
            if (operationLog.recordExecutionTime()) {
                long executionTime = System.currentTimeMillis() - startTime;
                logEntity.setExecutionTime(executionTime);
            }
            
            // 异步保存日志
            try {
                unifiedLogService.saveOperationLog(logEntity);
            } catch (Exception e) {
                log.error("保存操作日志失败", e);
            }
        }
        
        return result;
    }
    
    /**
     * 获取客户端IP地址
     * 
     * <p>支持多种代理情况下的真实IP获取，包括：</p>
     * <ul>
     *   <li>X-Forwarded-For</li>
     *   <li>Proxy-Client-IP</li>
     *   <li>WL-Proxy-Client-IP</li>
     *   <li>HTTP_CLIENT_IP</li>
     *   <li>HTTP_X_FORWARDED_FOR</li>
     *   <li>request.getRemoteAddr()</li>
     * </ul>
     */
    private String getClientIpAddress(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
}
