# TYLIN SAAS SDK 使用说明

## 概述

TYLIN SAAS SDK 是一个基于 Spring Boot 的通用功能 SDK，提供操作日志、文件存储等通用功能，支持多种存储方式的灵活配置。

## 功能特性

### 1. 操作日志功能
- **自动记录**：通过 `@OperationLog` 注解自动记录操作日志
- **多存储支持**：支持数据库、Elasticsearch 和双存储模式
- **高性能**：异步日志存储，不影响主业务流程
- **丰富查询**：支持复杂的日志查询和分析

### 2. 配置驱动
- **极简配置**：只需一个 `type` 配置项
- **自动切换**：Spring 根据配置自动创建对应的实现
- **条件化 Bean**：使用 `@ConditionalOnProperty` 实现条件化配置

## 快速开始

### 1. 添加依赖

在项目的 `pom.xml` 中添加 SDK 依赖：

```xml
<dependency>
    <groupId>com.tylin</groupId>
    <artifactId>tylin-saas-sdk</artifactId>
    <version>1.0-SNAPSHOT</version>
</dependency>
```

### 2. 配置日志存储方式

在 `application.yml` 中配置日志存储方式：

```yaml
app:
  log:
    storage:
      # 存储方式：database（数据库）、elasticsearch（Elasticsearch）或 dual（双存储）
      type: database
```

### 3. 使用操作日志注解

在需要记录日志的方法上添加 `@OperationLog` 注解：

```java
@RestController
@RequestMapping("/user")
public class UserController {

    @PostMapping("/create")
    @OperationLog(
        module = "用户管理", 
        operation = "CREATE", 
        description = "创建新用户",
        recordParams = true,
        recordExecutionTime = true
    )
    public ApiResponse<User> createUser(@RequestBody User user) {
        // 业务逻辑
        return ApiResponse.success(userService.createUser(user));
    }
}
```

## 配置说明

### 日志存储配置

| 配置项 | 类型 | 默认值 | 说明 |
|--------|------|--------|------|
| `app.log.storage.type` | String | database | 存储方式：database、elasticsearch、dual |

### 存储方式说明

#### 1. 数据库存储（默认）
```yaml
app:
  log:
    storage:
      type: database
```
- 使用 MySQL 数据库存储日志
- 适合中小型应用
- 查询性能一般，但稳定可靠

#### 2. Elasticsearch 存储
```yaml
app:
  log:
    storage:
      type: elasticsearch
```
- 使用 Elasticsearch 存储日志
- 需要配置 Elasticsearch 连接信息
- 适合需要全文搜索和复杂查询的场景

#### 3. 双存储模式
```yaml
app:
  log:
    storage:
      type: dual
```
- 同时使用数据库和 Elasticsearch 存储
- 提供数据冗余和备份
- 默认优先使用数据库，Elasticsearch 作为备份

## 注解说明

### @OperationLog

用于标记需要记录操作日志的方法。

#### 参数说明

| 参数 | 类型 | 默认值 | 说明 |
|------|------|--------|------|
| `module` | String | "" | 模块名称 |
| `operation` | String | "" | 操作类型（CREATE、UPDATE、DELETE、SELECT等） |
| `description` | String | "" | 操作描述 |
| `recordParams` | boolean | true | 是否记录请求参数 |
| `recordResult` | boolean | false | 是否记录响应结果 |
| `recordExecutionTime` | boolean | true | 是否记录执行时间 |

#### 使用示例

```java
// 基础用法
@OperationLog(module = "用户管理", operation = "CREATE", description = "创建新用户")
public User createUser(@RequestBody User user) {
    return userService.createUser(user);
}

// 完整配置
@OperationLog(
    module = "用户管理",
    operation = "UPDATE", 
    description = "更新用户信息",
    recordParams = true,
    recordResult = false,
    recordExecutionTime = true
)
public User updateUser(@RequestBody User user) {
    return userService.updateUser(user);
}
```

## 实现原理

### 1. 条件化配置

SDK 使用 `@ConditionalOnProperty` 注解实现条件化 Bean 创建：

```java
// 数据库存储实现
@Service
@ConditionalOnProperty(name = "app.log.storage.type", havingValue = "database", matchIfMissing = true)
public class DatabaseLogServiceImpl implements UnifiedLogService {
    // 数据库存储逻辑
}

// Elasticsearch 存储实现
@Service
@ConditionalOnProperty(name = "app.log.storage.type", havingValue = "elasticsearch")
public class ElasticsearchUnifiedLogServiceImpl implements UnifiedLogService {
    // Elasticsearch 存储逻辑
}

// 双存储实现
@Service
@ConditionalOnProperty(name = "app.log.storage.type", havingValue = "dual")
public class DualStorageLogServiceImpl implements UnifiedLogService {
    // 双存储逻辑
}
```

### 2. AOP 切面

通过 `OperationLogAspect` 切面拦截带有 `@OperationLog` 注解的方法：

```java
@Around("@annotation(operationLog)")
public Object around(ProceedingJoinPoint joinPoint, OperationLog operationLog) throws Throwable {
    // 记录操作日志
    // 执行目标方法
    // 记录执行结果
}
```

### 3. 异步处理

使用线程池异步处理日志存储，避免影响主业务流程：

```java
threadPoolExecutor.execute(() -> {
    // 异步保存日志
});
```

## 优势

1. **极简配置**：只需一个 `type` 配置项，无需其他复杂配置
2. **自动切换**：Spring 根据配置自动创建对应的实现
3. **性能优化**：只创建需要的 Bean，减少内存占用
4. **易于扩展**：添加新的存储方式只需新增实现类
5. **类型安全**：编译时确定存储方式，避免运行时错误
6. **默认合理**：双存储模式默认优先使用数据库，符合大多数场景

## 注意事项

1. **Elasticsearch 依赖**：使用 Elasticsearch 存储时需要确保 tylin-elastic-starter 依赖已正确配置
2. **索引创建**：Elasticsearch 索引会在首次使用时自动创建
3. **性能考虑**：大量日志数据时建议使用 Elasticsearch 存储
4. **数据迁移**：从数据库切换到 Elasticsearch 时，历史数据需要手动迁移
5. **监控建议**：建议监控 Elasticsearch 集群状态和性能指标

## 版本兼容性

- Spring Boot: 2.7.2+
- Elasticsearch: 7.17.21
- Java: 8+

## 许可证

MIT License
