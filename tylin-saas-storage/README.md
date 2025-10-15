# Tylin SaaS Storage 模块

## 功能概述

Tylin SaaS Storage 模块提供了完整的文件上传和附件管理功能，支持多种存储服务提供商，包括阿里云OSS、腾讯云COS、MinIO等。

## 主要功能

### 1. 文件上传
- 单文件上传
- 多文件批量上传
- 头像上传
- 文档上传
- 支持多种文件格式

### 2. 附件管理
- 附件信息查询和更新
- 附件删除（支持单个和批量删除）
- 附件状态管理（公开/私有）
- 文件下载和预览
- 分页查询

### 3. 存储服务支持
- 阿里云OSS
- 腾讯云COS
- MinIO
- 其他兼容S3协议的存储服务

## 数据库表结构

```sql
CREATE TABLE `sys_attachment` (
  `id` bigint unsigned NOT NULL COMMENT '主键ID',
  `file_name` varchar(255) NOT NULL COMMENT '文件原始名称',
  `file_ext` varchar(50) DEFAULT NULL COMMENT '文件扩展名，如 jpg、pdf',
  `file_size` bigint DEFAULT NULL COMMENT '文件大小（字节）',
  `mime_type` varchar(100) DEFAULT NULL COMMENT '文件MIME类型，如 image/png',
  `storage_provider` enum('aliyun','tencent','minio','other') NOT NULL DEFAULT 'aliyun' COMMENT '存储服务提供商',
  `bucket_name` varchar(255) DEFAULT NULL COMMENT 'OSS存储桶名称',
  `object_key` varchar(512) NOT NULL COMMENT '对象存储路径（Key）',
  `file_url` varchar(1024) DEFAULT NULL COMMENT '文件完整访问URL（含签名或直链）',
  `biz_type` varchar(100) DEFAULT NULL COMMENT '业务类型（如 article、user_avatar、order_attachment）',
  `biz_id` bigint DEFAULT NULL COMMENT '业务主键ID（对应业务表ID）',
  `is_public` tinyint(1) DEFAULT '1' COMMENT '是否公开可访问：1是，0否',
  `is_delete` tinyint(1) DEFAULT '1' COMMENT '状态：1已删除，0有效',
  `create_by` varchar(20) DEFAULT NULL COMMENT '创建人ID',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_biz` (`biz_type`,`biz_id`),
  KEY `idx_storage_provider` (`storage_provider`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='附件表';
```

## API 接口

### 文件上传接口

#### 1. 单文件上传
```
POST /upload/single
```

**参数：**
- `file`: 上传的文件（MultipartFile）
- `bizType`: 业务类型（必填）
- `bizId`: 业务主键ID（可选）
- `isPublic`: 是否公开（默认1）
- `storageProvider`: 存储服务提供商（默认aliyun）
- `bucketName`: 存储桶名称（可选）

#### 2. 多文件上传
```
POST /upload/multiple
```

**参数：**
- `files`: 文件数组（MultipartFile[]）
- 其他参数同单文件上传

#### 3. 头像上传
```
POST /upload/avatar
```

**参数：**
- `file`: 头像文件（MultipartFile）
- `userId`: 用户ID（可选）

#### 4. 文档上传
```
POST /upload/document
```

**参数：**
- `file`: 文档文件（MultipartFile）
- `bizType`: 业务类型（必填）
- `bizId`: 业务主键ID（可选）

### 附件管理接口

#### 1. 更新附件信息
```
POST /attachment/update
```

#### 2. 删除附件
```
GET /attachment/delete/{id}
```

#### 3. 批量删除附件
```
POST /attachment/batch-delete
```

#### 4. 获取附件详情
```
GET /attachment/detail/{id}
```

#### 5. 分页查询附件
```
POST /attachment/page
```

#### 6. 更新附件状态
```
POST /attachment/status
```

#### 7. 根据业务获取附件列表
```
GET /attachment/list-by-biz
```

#### 8. 获取下载URL
```
GET /attachment/download-url/{id}
```

#### 9. 获取预览URL
```
GET /attachment/preview-url/{id}
```

## 权限配置

需要配置以下权限：
- `upload:single` - 单文件上传
- `upload:multiple` - 多文件上传
- `upload:avatar` - 头像上传
- `upload:document` - 文档上传
- `upload:download` - 文件下载
- `upload:preview` - 文件预览
- `attachment:edit` - 编辑附件
- `attachment:delete` - 删除附件
- `attachment:batch-delete` - 批量删除附件
- `attachment:view` - 查看附件
- `attachment:list` - 附件列表
- `attachment:status` - 修改附件状态
- `attachment:list-by-biz` - 按业务查询附件
- `attachment:download` - 附件下载
- `attachment:preview` - 附件预览
- `attachment:statistics` - 附件统计

## 使用示例

### 1. 上传用户头像
```javascript
const formData = new FormData();
formData.append('file', avatarFile);
formData.append('userId', '123');

fetch('/upload/avatar', {
  method: 'POST',
  body: formData
})
.then(response => response.json())
.then(data => {
  console.log('上传成功:', data);
});
```

### 2. 上传文章附件
```javascript
const formData = new FormData();
formData.append('file', documentFile);
formData.append('bizType', 'article');
formData.append('bizId', '456');

fetch('/upload/document', {
  method: 'POST',
  body: formData
})
.then(response => response.json())
.then(data => {
  console.log('上传成功:', data);
});
```

### 3. 查询附件列表
```javascript
fetch('/attachment/list-by-biz?bizType=article&bizId=456', {
  method: 'GET'
})
.then(response => response.json())
.then(data => {
  console.log('附件列表:', data);
});
```

## 扩展说明

### 1. 存储服务集成
当前实现已集成 Tylin OSS Starter，支持多种对象存储服务：
- **MinIO（推荐）**：开源对象存储，适合开发和测试环境
- **阿里云OSS**：使用阿里云SDK
- **腾讯云COS**：使用腾讯云SDK

**核心特性：**
- 统一的 `OssService` 接口
- 配置驱动的存储服务选择
- 自动文件上传、下载、删除
- 签名URL生成
- 文件存在性检查

**MinIO 配置示例：**
```yaml
tylin:
  oss:
    type: minio
    minio:
      endpoint: http://localhost:9000
      access-key: minioadmin
      secret-key: minioadmin
      bucket-name: tylin-storage
    upload:
      max-file-size: 10485760  # 10MB
      path-prefix: uploads
      allowed-types:
        - jpg
        - jpeg
        - png
        - gif
        - pdf
        - doc
        - docx
        - zip
        - mp4
        - mp3
```

**MinIO 快速启动：**
```bash
# 使用 Docker 启动 MinIO
docker run -d \
  --name minio \
  -p 9000:9000 \
  -p 9001:9001 \
  -e "MINIO_ROOT_USER=minioadmin" \
  -e "MINIO_ROOT_PASSWORD=minioadmin" \
  minio/minio server /data --console-address ":9001"
```

### 2. 文件类型限制
可以根据业务需求添加文件类型和大小限制：
- 图片文件：jpg, png, gif等
- 文档文件：pdf, doc, docx等
- 视频文件：mp4, avi等
- 音频文件：mp3, wav等

### 3. 安全考虑
- 文件类型验证
- 文件大小限制
- 恶意文件检测
- 访问权限控制
- 签名URL生成

## 技术栈

- Spring Boot 2.7.2
- MyBatis Plus 3.5.3.1
- Spring Security
- Swagger/OpenAPI 3
- Hutool工具类
- Lombok
- Tylin OSS Starter（支持 MinIO、阿里云OSS、腾讯云COS）

## 注意事项

1. 确保数据库表已创建
2. 配置存储服务相关参数
3. 设置适当的文件上传大小限制
4. 配置安全策略和权限
5. 定期清理无效的附件记录
