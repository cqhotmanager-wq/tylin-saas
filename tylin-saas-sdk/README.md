# 日志SDK模块架构说明

## 模块结构

### 1. tylin-saas-log-sdk (基础日志包)
**功能**: 提供统一的日志接口和通用组件
- **LogService**: 统一的日志服务接口
- **OperationLog**: 操作日志注解
- **OperationLogAspect**: 操作日志切面
- **Log**: 通用日志实体类
- **LogQueryParam**: 日志查询参数
- **LogResult**: 日志查询结果
- **LogSdkAutoConfiguration**: 基础自动配置

### 2. tylin-saas-log-database (数据库日志模块)
**功能**: 专门用于数据库日志存储
- **DatabaseLogService**: 数据库日志服务接口 (继承LogService)
- **DatabaseLogServiceImpl**: 数据库日志服务实现
- **LogMapper**: MyBatis-Plus数据访问层
- **DatabaseLogAutoConfiguration**: 数据库日志自动配置

### 3. tylin-saas-log-elasticsearch (Elasticsearch日志模块)
**功能**: 专门用于Elasticsearch日志存储
- **ElasticsearchLogService**: Elasticsearch日志服务接口 (继承LogService)
- **ElasticsearchLogServiceImpl**: Elasticsearch日志服务实现
- **ElasticsearchLogRepository**: Elasticsearch数据访问层
- **ElasticsearchLog**: Elasticsearch专用日志实体
- **ElasticsearchLogAutoConfiguration**: Elasticsearch日志自动配置

## 使用方式

### 1. 引入依赖

#### 使用数据库存储
```xml
<dependency>
    <groupId>com.tylin.log.sdk</groupId>
    <artifactId>tylin-saas-log-database</artifactId>
    <version>1.0-SNAPSHOT</version>
</dependency>
```

#### 使用Elasticsearch存储
```xml
<dependency>
    <groupId>com.tylin.log.sdk</groupId>
    <artifactId>tylin-saas-log-elasticsearch</artifactId>
    <version>1.0-SNAPSHOT</version>
</dependency>
```

### 2. 配置选择

```yaml
app:
  log:
    storage:
      type: database  # 或 elasticsearch
```

- 当 `type: database` 时，只有数据库日志模块会被激活
- 当 `type: elasticsearch` 时，只有Elasticsearch日志模块会被激活

### 3. 使用注解记录日志

```java
@OperationLog(
    module = "用户管理",
    operation = "CREATE", 
    description = "创建新用户",
    recordParams = true,
    recordResult = false,
    recordExecutionTime = true
)
public User createUser(@RequestBody User user) {
    return userService.createUser(user);
}
```

### 4. 编程方式使用

```java
@Autowired
private LogService logService;

// 保存日志
Log log = new Log();
log.setLogType("OPERATION");
log.setModule("用户管理");
log.setDescription("手动创建用户");
logService.saveOperationLog(log);

// 查询日志
LogQueryParam param = new LogQueryParam();
param.setLogType("OPERATION");
param.setUsername("admin");
IPage<LogResult> result = logService.getLogPage(param, 1, 10);
```

## 架构优势

1. **模块化设计**: 基础包提供统一接口，实现包提供具体功能
2. **条件激活**: 根据配置自动选择激活哪个存储模块
3. **统一接口**: 使用相同的LogService接口，切换存储方式无需修改代码
4. **无重复代码**: 相同的类统一放在基础包中
5. **易于扩展**: 可以轻松添加新的存储方式（如MongoDB、Redis等）

## 依赖关系

```
tylin-saas-log-sdk (基础包)
├── tylin-saas-log-database (数据库实现)
└── tylin-saas-log-elasticsearch (Elasticsearch实现)
```

每个实现模块都依赖基础包，基础包不依赖任何实现模块，实现了良好的解耦。