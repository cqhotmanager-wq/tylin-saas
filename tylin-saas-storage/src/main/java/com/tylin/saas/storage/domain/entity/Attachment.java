package com.tylin.saas.storage.domain.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.tylin.data.entity.BaseNotUpdateEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * <p>
 * 附件表
 * </p>
 *
 * @author reagan
 * @since 2025-01-27
 */
@Getter
@Setter
@TableName("sys_attachment")
@Schema(description = "附件表")
public class Attachment extends BaseNotUpdateEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "文件原始名称")
    @TableField("file_name")
    private String fileName;

    @Schema(description = "文件扩展名，如 jpg、pdf")
    @TableField("file_ext")
    private String fileExt;

    @Schema(description = "文件大小（字节）")
    @TableField("file_size")
    private Long fileSize;

    @Schema(description = "文件MIME类型，如 image/png")
    @TableField("mime_type")
    private String mimeType;

    @Schema(description = "存储服务提供商")
    @TableField("storage_provider")
    private String storageProvider;

    @Schema(description = "OSS存储桶名称")
    @TableField("bucket_name")
    private String bucketName;

    @Schema(description = "对象存储路径（Key）")
    @TableField("object_key")
    private String objectKey;

    @Schema(description = "文件完整访问URL（含签名或直链）")
    @TableField("file_url")
    private String fileUrl;

    @Schema(description = "业务类型（如 article、user_avatar、order_attachment）")
    @TableField("biz_type")
    private String bizType;

    @Schema(description = "业务主键ID（对应业务表ID）")
    @TableField("biz_id")
    private Long bizId;

    @Schema(description = "是否公开可访问：1是，0否")
    @TableField("is_public")
    private Integer isPublic;


}
