package com.tylin.saas.storage.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * OSS配置属性类
 * 从配置文件中读取OSS相关配置
 *
 * @author reagan
 * @since 2025-01-27
 */
@Data
@Component
@ConfigurationProperties(prefix = "app.oss")
public class OssConfigProperties {

    /**
     * OSS类型
     */
    private String type = "minio";

    /**
     * MinIO配置
     */
    private Minio minio = new Minio();

    /**
     * MinIO配置类
     */
    @Data
    public static class Minio {
        /**
         * MinIO端点
         */
        private String endpoint = "http://localhost:9000";

        /**
         * 访问密钥
         */
        private String accessKey;

        /**
         * 秘密密钥
         */
        private String secretKey;

        /**
         * 存储桶名称
         */
        private String bucketName = "tylin-saas";
    }

    /**
     * 获取当前存储桶名称
     */
    public String getBucketName() {
        if ("minio".equals(type)) {
            return minio.getBucketName();
        }
        // 可以根据其他OSS类型添加相应的逻辑
        return "default-bucket";
    }

    /**
     * 获取当前存储服务提供商
     */
    public String getStorageProvider() {
        return type;
    }
}
