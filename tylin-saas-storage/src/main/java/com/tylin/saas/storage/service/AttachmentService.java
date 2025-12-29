package com.tylin.saas.storage.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.tylin.saas.storage.domain.entity.Attachment;
import com.tylin.saas.storage.domain.param.attachment.AttachmentQueryParam;
import com.tylin.saas.storage.domain.param.attachment.AttachmentStatusParam;
import com.tylin.saas.storage.domain.param.attachment.AttachmentUpdateParam;
import com.tylin.saas.storage.domain.param.attachment.FileUploadParam;
import com.tylin.saas.storage.domain.result.attachment.AttachmentDetailResult;
import com.tylin.saas.storage.domain.result.attachment.AttachmentResult;
import com.tylin.saas.storage.domain.result.attachment.FileUploadResult;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * <p>
 * 附件表 服务类
 * </p>
 *
 * @author reagan
 * @since 2025-01-27
 */
public interface AttachmentService extends IService<Attachment> {

    /**
     * 上传文件
     *
     * @param file 文件
     * @param param 上传参数
     * @return 上传结果
     */
    FileUploadResult uploadFile(MultipartFile file, FileUploadParam param);

    /**
     * 更新附件信息
     *
     * @param param 更新附件参数
     * @return 是否成功
     */
    Boolean updateAttachment(AttachmentUpdateParam param);

    /**
     * 删除附件
     *
     * @param id 附件ID
     * @return 是否成功
     */
    Boolean deleteAttachment(Long id);

    /**
     * 根据ID获取附件详情
     *
     * @param id 附件ID
     * @return 附件详情
     */
    AttachmentDetailResult getAttachmentDetail(Long id);

    /**
     * 分页查询附件列表
     *
     * @param param 查询参数
     * @param pageNum 页码
     * @param pageSize 页大小
     * @return 附件列表
     */
    IPage<AttachmentResult> getAttachmentPage(AttachmentQueryParam param, Integer pageNum, Integer pageSize);

    /**
     * 修改附件公开状态
     *
     * @param param 修改状态参数
     * @return 是否成功
     */
    Boolean updateAttachmentStatus(AttachmentStatusParam param);

    /**
     * 根据业务类型和业务ID获取附件列表
     *
     * @param bizType 业务类型
     * @param bizId 业务ID
     * @return 附件列表
     */
    List<AttachmentResult> getAttachmentsByBiz(String bizType, Long bizId);

    /**
     * 根据对象存储路径获取附件
     *
     * @param objectKey 对象存储路径
     * @return 附件信息
     */
    Attachment getAttachmentByObjectKey(String objectKey);

    /**
     * 批量删除附件
     *
     * @param ids 附件ID列表
     * @return 是否成功
     */
    Boolean batchDeleteAttachments(List<Long> ids);

    /**
     * 获取文件下载URL
     *
     * @param id 附件ID
     * @return 下载URL
     */
    String getDownloadUrl(Long id);

    /**
     * 获取文件预览URL
     *
     * @param id 附件ID
     * @return 预览URL
     */
    String getPreviewUrl(Long id);

}
