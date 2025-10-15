package com.tylin.saas.storage.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.tylin.common.constant.HttpStatus;
import com.tylin.common.exception.ServiceException;
import com.tylin.oss.util.OssUtil;
import com.tylin.saas.storage.domain.converter.AttachmentConverter;
import com.tylin.saas.storage.domain.entity.Attachment;
import com.tylin.saas.storage.domain.param.attachment.AttachmentQueryParam;
import com.tylin.saas.storage.domain.param.attachment.AttachmentStatusParam;
import com.tylin.saas.storage.domain.param.attachment.AttachmentUpdateParam;
import com.tylin.saas.storage.domain.param.attachment.FileUploadParam;
import com.tylin.saas.storage.domain.result.attachment.AttachmentDetailResult;
import com.tylin.saas.storage.domain.result.attachment.AttachmentResult;
import com.tylin.saas.storage.domain.result.attachment.FileUploadResult;
import com.tylin.saas.storage.mapper.AttachmentMapper;
import com.tylin.saas.storage.service.AttachmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * 附件表 服务实现类
 * </p>
 *
 * @author reagan
 * @since 2025-01-27
 */
@Service
public class AttachmentServiceImpl extends ServiceImpl<AttachmentMapper, Attachment> implements AttachmentService {

    //注入 OSS 工具类
    @Autowired
    private OssUtil ossUtil;


    @Override
    @Transactional(rollbackFor = Exception.class)
    public FileUploadResult uploadFile(MultipartFile file, FileUploadParam param) {
        FileUploadResult result = new FileUploadResult();
        
        try {
            // 验证文件
            if (file == null || file.isEmpty()) {
                result.setSuccess(false);
                result.setErrorMessage("文件不能为空");
                return result;
            }

            // 获取文件信息
            String originalFilename = file.getOriginalFilename();
            String fileExt = getFileExtension(originalFilename);
            Long fileSize = file.getSize();
            String mimeType = file.getContentType();

            // 验证文件
            validateFile(file);

            // 使用 OSS 工具类上传文件
            String fileUrl;
            try {
                fileUrl = ossUtil.uploadFile(file, param.getBizType());
            } catch (Exception e) {
                throw new ServiceException("文件上传失败: " + e.getMessage(), HttpStatus.ERROR);
            }

            // 从URL中提取objectKey（OssUtil生成的URL格式需要解析）
            String objectKey = extractObjectKeyFromUrl(fileUrl);

            // 创建附件记录
            Attachment attachment = new Attachment();
            attachment.setFileName(originalFilename);
            attachment.setFileExt(fileExt);
            attachment.setFileSize(fileSize);
            attachment.setMimeType(mimeType);
            attachment.setStorageProvider(param.getStorageProvider() != null ? param.getStorageProvider() : ossUtil.getCurrentOssType());
            attachment.setBucketName(param.getBucketName());
            attachment.setObjectKey(objectKey);
            attachment.setFileUrl(fileUrl);
            attachment.setBizType(param.getBizType());
            attachment.setBizId(param.getBizId());
            attachment.setIsPublic(param.getIsPublic() != null ? param.getIsPublic() : 1);
            attachment.setIsDeleted(0);
            attachment.setCreateTime(LocalDateTime.now());

            // 保存附件记录
            this.save(attachment);

            // 设置返回结果
            result.setAttachmentId(attachment.getId());
            result.setFileName(originalFilename);
            result.setFileSize(fileSize);
            result.setMimeType(mimeType);
            result.setFileUrl(fileUrl);
            result.setObjectKey(objectKey);
            result.setSuccess(true);

        } catch (Exception e) {
            result.setSuccess(false);
            result.setErrorMessage("文件上传失败：" + e.getMessage());
        }

        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateAttachment(AttachmentUpdateParam param) {
        // 检查附件是否存在
        Attachment existAttachment = this.getById(param.getId());
        if (existAttachment == null) {
            throw new ServiceException("附件不存在", HttpStatus.ERROR);
        }

        // 转换为实体对象
        Attachment attachment = AttachmentConverter.toEntity(param);


        return this.updateById(attachment);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean deleteAttachment(Long id) {
        // 检查附件是否存在
        Attachment attachment = this.getById(id);
        if (attachment == null) {
            throw new ServiceException("附件不存在", HttpStatus.ERROR);
        }

        try {
            // 从 OSS 中删除文件
            if (StringUtils.hasText(attachment.getObjectKey())) {
                boolean deleted = ossUtil.deleteFile(attachment.getObjectKey());
                if (!deleted) {
                    // 如果 OSS 删除失败，记录日志但不影响数据库删除
                    System.err.println("OSS 文件删除失败: " + attachment.getObjectKey());
                }
            }
        } catch (Exception e) {
            // 如果 OSS 删除失败，记录日志但不影响数据库删除
            System.err.println("OSS 文件删除异常: " + e.getMessage());
        }

        // 逻辑删除数据库记录
        return this.removeById(id);
    }

    @Override
    public AttachmentDetailResult getAttachmentDetail(Long id) {
        Attachment attachment = this.getById(id);
        if (attachment == null) {
            throw new ServiceException("附件不存在", HttpStatus.ERROR);
        }

        return AttachmentConverter.toDetailResult(attachment);
    }

    @Override
    public IPage<AttachmentResult> getAttachmentPage(AttachmentQueryParam param, Integer pageNum, Integer pageSize) {
        // 构建查询条件
        LambdaQueryWrapper<Attachment> queryWrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(param.getFileName())) {
            queryWrapper.like(Attachment::getFileName, param.getFileName());
        }
        if (StringUtils.hasText(param.getFileExt())) {
            queryWrapper.eq(Attachment::getFileExt, param.getFileExt());
        }
        if (StringUtils.hasText(param.getMimeType())) {
            queryWrapper.like(Attachment::getMimeType, param.getMimeType());
        }
        if (StringUtils.hasText(param.getStorageProvider())) {
            queryWrapper.eq(Attachment::getStorageProvider, param.getStorageProvider());
        }
        if (StringUtils.hasText(param.getBizType())) {
            queryWrapper.eq(Attachment::getBizType, param.getBizType());
        }
        if (param.getBizId() != null) {
            queryWrapper.eq(Attachment::getBizId, param.getBizId());
        }
        if (param.getIsPublic() != null) {
            queryWrapper.eq(Attachment::getIsPublic, param.getIsPublic());
        }
        if (StringUtils.hasText(param.getCreateTimeStart())) {
            queryWrapper.ge(Attachment::getCreateTime, param.getCreateTimeStart());
        }
        if (StringUtils.hasText(param.getCreateTimeEnd())) {
            queryWrapper.le(Attachment::getCreateTime, param.getCreateTimeEnd());
        }
        if (param.getFileSizeMin() != null) {
            queryWrapper.ge(Attachment::getFileSize, param.getFileSizeMin());
        }
        if (param.getFileSizeMax() != null) {
            queryWrapper.le(Attachment::getFileSize, param.getFileSizeMax());
        }

        // 按创建时间倒序排列
        queryWrapper.orderByDesc(Attachment::getCreateTime);

        // 分页查询
        Page<Attachment> page = new Page<>(pageNum, pageSize);
        IPage<Attachment> attachmentPage = this.page(page, queryWrapper);

        // 转换为结果对象
        Page<AttachmentResult> resultPage = new Page<>(pageNum, pageSize);
        resultPage.setTotal(attachmentPage.getTotal());
        resultPage.setPages(attachmentPage.getPages());
        resultPage.setCurrent(attachmentPage.getCurrent());
        resultPage.setSize(attachmentPage.getSize());

        List<AttachmentResult> attachmentResults = AttachmentConverter.toResultList(attachmentPage.getRecords());
        resultPage.setRecords(attachmentResults);

        return resultPage;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateAttachmentStatus(AttachmentStatusParam param) {
        Attachment attachment = this.getById(param.getId());
        if (attachment == null) {
            throw new ServiceException("附件不存在", HttpStatus.ERROR);
        }

        attachment.setIsPublic(param.getIsPublic());
        return this.updateById(attachment);
    }

    @Override
    public List<AttachmentResult> getAttachmentsByBiz(String bizType, Long bizId) {
        LambdaQueryWrapper<Attachment> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Attachment::getBizType, bizType)
                .eq(Attachment::getBizId, bizId)
                .orderByDesc(Attachment::getCreateTime);

        List<Attachment> attachments = this.list(queryWrapper);
        return AttachmentConverter.toResultList(attachments);
    }

    @Override
    public Attachment getAttachmentByObjectKey(String objectKey) {
        LambdaQueryWrapper<Attachment> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Attachment::getObjectKey, objectKey);
        return this.getOne(queryWrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean batchDeleteAttachments(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return false;
        }

        // 查询所有附件信息
        List<Attachment> attachments = this.listByIds(ids);
        
        // 批量删除 OSS 文件
        for (Attachment attachment : attachments) {
            try {
                if (StringUtils.hasText(attachment.getObjectKey())) {
                    boolean deleted = ossUtil.deleteFile(attachment.getObjectKey());
                    if (!deleted) {
                        System.err.println("OSS 文件删除失败: " + attachment.getObjectKey());
                    }
                }
            } catch (Exception e) {
                System.err.println("OSS 文件删除异常: " + e.getMessage());
            }
        }

        // 批量删除数据库记录
        return this.removeByIds(ids);
    }

    @Override
    public String getDownloadUrl(Long id) {
        Attachment attachment = this.getById(id);
        if (attachment == null) {
            throw new ServiceException("附件不存在", HttpStatus.ERROR);
        }

        try {
            // 使用 OSS 工具类生成带签名的下载URL，1小时过期
            return ossUtil.getFileUrl(attachment.getObjectKey(), 3600);
        } catch (Exception e) {
            throw new ServiceException("获取下载URL失败: " + e.getMessage(), HttpStatus.ERROR);
        }
    }

    @Override
    public String getPreviewUrl(Long id) {
        Attachment attachment = this.getById(id);
        if (attachment == null) {
            throw new ServiceException("附件不存在", HttpStatus.ERROR);
        }

        try {
            // 使用 OSS 工具类生成预览URL，2小时过期
            // 对于图片文件，可以直接返回URL
            // 对于文档文件，可能需要转换为图片格式
            return ossUtil.getFileUrl(attachment.getObjectKey(), 7200);
        } catch (Exception e) {
            throw new ServiceException("获取预览URL失败: " + e.getMessage(), HttpStatus.ERROR);
        }
    }

    /**
     * 获取文件扩展名
     */
    private String getFileExtension(String filename) {
        if (filename == null || filename.isEmpty()) {
            return "";
        }
        int lastDotIndex = filename.lastIndexOf('.');
        if (lastDotIndex == -1 || lastDotIndex == filename.length() - 1) {
            return "";
        }
        return filename.substring(lastDotIndex + 1).toLowerCase();
    }


    /**
     * 验证文件
     */
    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ServiceException("文件不能为空", HttpStatus.ERROR);
        }

        // 文件大小限制（默认10MB）
        long maxSize = 10 * 1024 * 1024; // 10MB
        if (file.getSize() > maxSize) {
            throw new ServiceException("文件大小不能超过10MB", HttpStatus.ERROR);
        }

        // 文件类型验证
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || originalFilename.trim().isEmpty()) {
            throw new ServiceException("文件名不能为空", HttpStatus.ERROR);
        }

        String fileExt = getFileExtension(originalFilename);
        if (fileExt.isEmpty()) {
            throw new ServiceException("文件必须有扩展名", HttpStatus.ERROR);
        }

        // 检查文件扩展名是否允许
        if (!isAllowedFileType(fileExt)) {
            throw new ServiceException("不支持的文件类型: " + fileExt, HttpStatus.ERROR);
        }
    }

    /**
     * 检查文件类型是否允许
     */
    private boolean isAllowedFileType(String fileExt) {
        String[] allowedTypes = {
            // 图片
            "jpg", "jpeg", "png", "gif", "bmp", "webp", "svg",
            // 文档
            "pdf", "doc", "docx", "xls", "xlsx", "ppt", "pptx", "txt", "rtf",
            // 压缩包
            "zip", "rar", "7z", "tar", "gz",
            // 视频
            "mp4", "avi", "mov", "wmv", "flv", "mkv", "webm",
            // 音频
            "mp3", "wav", "flac", "aac", "ogg", "wma"
        };

        String ext = fileExt.toLowerCase();
        for (String allowedType : allowedTypes) {
            if (allowedType.equals(ext)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 从URL中提取objectKey
     * 由于OssUtil内部生成objectKey，我们需要从返回的URL中解析出来
     */
    private String extractObjectKeyFromUrl(String fileUrl) {
        if (fileUrl == null || fileUrl.isEmpty()) {
            return "";
        }
        
        try {
            // 假设URL格式为: http://domain/bucket/path/to/file
            // 需要提取path/to/file部分作为objectKey
            java.net.URL url = new java.net.URL(fileUrl);
            String path = url.getPath();
            
            // 移除开头的斜杠
            if (path.startsWith("/")) {
                path = path.substring(1);
            }
            
            // 移除bucket名称（假设bucket是路径的第一部分）
            int firstSlashIndex = path.indexOf("/");
            if (firstSlashIndex > 0) {
                path = path.substring(firstSlashIndex + 1);
            }
            
            return path;
        } catch (Exception e) {
            // 如果解析失败，返回空字符串
            return "";
        }
    }

}
