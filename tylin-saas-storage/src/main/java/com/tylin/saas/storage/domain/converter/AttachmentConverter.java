package com.tylin.saas.storage.domain.converter;

import cn.hutool.core.bean.BeanUtil;
import com.tylin.saas.storage.domain.entity.Attachment;
import com.tylin.saas.storage.domain.param.attachment.AttachmentUpdateParam;
import com.tylin.saas.storage.domain.result.attachment.AttachmentDetailResult;
import com.tylin.saas.storage.domain.result.attachment.AttachmentResult;

import java.util.List;
import java.util.stream.Collectors;

/**
 * <p>
 * 附件转换器
 * </p>
 *
 * @author reagan
 * @since 2025-01-27
 */
public class AttachmentConverter {

    // Param -> Entity
    public static Attachment toEntity(AttachmentUpdateParam param) {
        if (param == null) {
            return null;
        }
        Attachment attachment = new Attachment();
        BeanUtil.copyProperties(param, attachment);
        return attachment;
    }

    // Entity -> Result
    public static AttachmentResult toResult(Attachment attachment) {
        if (attachment == null) {
            return null;
        }
        AttachmentResult result = new AttachmentResult();
        BeanUtil.copyProperties(attachment, result);
        return result;
    }

    public static AttachmentDetailResult toDetailResult(Attachment attachment) {
        if (attachment == null) {
            return null;
        }
        AttachmentDetailResult result = new AttachmentDetailResult();
        BeanUtil.copyProperties(attachment, result);
        
        // 设置格式化文件大小
        if (attachment.getFileSize() != null) {
            result.setFileSizeFormatted(formatFileSize(attachment.getFileSize()));
        }
        
        // 设置文件类型分类
        result.setFileTypeCategory(getFileTypeCategory(attachment.getFileExt()));
        
        // 设置是否可预览
        result.setCanPreview(canPreview(attachment.getFileExt()));
        
        return result;
    }

    // List转换
    public static List<AttachmentResult> toResultList(List<Attachment> attachments) {
        if (attachments == null) {
            return null;
        }
        return attachments.stream()
                .map(AttachmentConverter::toResult)
                .collect(Collectors.toList());
    }

    /**
     * 格式化文件大小
     */
    private static String formatFileSize(Long size) {
        if (size == null) {
            return "0 B";
        }
        
        if (size < 1024) {
            return size + " B";
        } else if (size < 1024 * 1024) {
            return String.format("%.1f KB", size / 1024.0);
        } else if (size < 1024 * 1024 * 1024) {
            return String.format("%.1f MB", size / (1024.0 * 1024.0));
        } else {
            return String.format("%.1f GB", size / (1024.0 * 1024.0 * 1024.0));
        }
    }

    /**
     * 获取文件类型分类
     */
    private static String getFileTypeCategory(String fileExt) {
        if (fileExt == null) {
            return "unknown";
        }
        
        String ext = fileExt.toLowerCase();
        if (ext.matches("jpg|jpeg|png|gif|bmp|webp|svg")) {
            return "image";
        } else if (ext.matches("mp4|avi|mov|wmv|flv|mkv|webm")) {
            return "video";
        } else if (ext.matches("mp3|wav|flac|aac|ogg|wma")) {
            return "audio";
        } else if (ext.matches("pdf|doc|docx|xls|xlsx|ppt|pptx|txt|rtf")) {
            return "document";
        } else if (ext.matches("zip|rar|7z|tar|gz")) {
            return "archive";
        } else {
            return "other";
        }
    }

    /**
     * 判断是否可预览
     */
    private static Boolean canPreview(String fileExt) {
        if (fileExt == null) {
            return false;
        }
        
        String ext = fileExt.toLowerCase();
        return ext.matches("jpg|jpeg|png|gif|bmp|webp|pdf|txt|mp4|avi|mov|mp3|wav");
    }

}
