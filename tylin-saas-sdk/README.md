# TYLIN SAAS SDK

## 概述

TYLIN SAAS SDK 是一个基于 Spring Boot 的通用功能 SDK 集合，提供各种通用功能的模块化实现。

## 模块结构

### 1. tylin-saas-log-sdk
操作日志功能 SDK，提供：
- 自动操作日志记录
- 多存储支持（数据库、Elasticsearch、双存储）
- 高性能异步处理
- 丰富的查询和分析功能

## 快速开始

### 添加依赖

在项目的 `pom.xml` 中添加需要的 SDK 依赖：

```xml
<!-- 操作日志 SDK -->
<dependency>
    <groupId>com.tylin</groupId>
    <artifactId>tylin-saas-log-sdk</artifactId>
    <version>1.0-SNAPSHOT</version>
</dependency>
```

### 配置

在 `application.yml` 中配置相应的功能：

```yaml
# 操作日志配置
app:
  log:
    storage:
      type: database  # database, elasticsearch, dual
```

### 使用

```java
// 使用操作日志注解
@PostMapping("/create")
@OperationLog(module = "用户管理", operation = "CREATE", description = "创建新用户")
public ApiResponse<User> createUser(@RequestBody User user) {
    return ApiResponse.success(userService.createUser(user));
}
```

## 模块说明

### tylin-saas-log-sdk

详细使用说明请参考：[tylin-saas-log-sdk README](tylin-saas-log-sdk/README.md)

## 版本兼容性

- Spring Boot: 2.7.2+
- Java: 8+

## 许可证

MIT License
