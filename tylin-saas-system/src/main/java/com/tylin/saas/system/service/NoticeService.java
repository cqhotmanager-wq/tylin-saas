package com.tylin.saas.system.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.tylin.saas.system.domain.entity.Notice;
import com.tylin.saas.system.domain.param.notice.NoticeCreateParam;
import com.tylin.saas.system.domain.param.notice.NoticeQueryParam;
import com.tylin.saas.system.domain.param.notice.NoticeStatusUpdateParam;
import com.tylin.saas.system.domain.param.notice.NoticeUpdateParam;
import com.tylin.saas.system.domain.result.notice.NoticeDetailResult;
import com.tylin.saas.system.domain.result.notice.NoticeResult;

import java.util.List;

/**
 * <p>
 * 系统公告表 服务类
 * </p>
 *
 *
 * @author reagan
 * @since 2025-09-12
 */
public interface NoticeService extends IService<Notice>, BaseService {

    /**
     * 创建公告
     *
     * @param param 创建公告参数
     * @return 公告ID
     */
    Long createNotice(NoticeCreateParam param);

    /**
     * 更新公告
     *
     * @param param 更新公告参数
     * @return 是否成功
     */
    Boolean updateNotice(NoticeUpdateParam param);

    /**
     * 删除公告
     *
     * @param id 公告ID
     * @return 是否成功
     */
    Boolean deleteNotice(Long id);

    /**
     * 根据ID获取公告详情
     *
     * @param id 公告ID
     * @return 公告详情
     */
    NoticeDetailResult getNoticeDetail(Long id);

    /**
     * 分页查询公告列表
     *
     * @param param 查询参数
     * @param pageNum 页码
     * @param pageSize 页大小
     * @return 公告列表
     */
    IPage<NoticeResult> getNoticePage(NoticeQueryParam param, Integer pageNum, Integer pageSize);

    /**
     * 更新公告状态
     *
     * @param param 更新公告状态参数
     * @return 是否成功
     */
    Boolean updateNoticeStatus(NoticeStatusUpdateParam param);

    /**
     * 获取用户未读公告数量
     *
     * @param userId 用户ID
     * @return 未读公告数量
     */
    Long getUnreadNoticeCount(Long userId);

    /**
     * 获取用户公告列表
     *
     * @param userId 用户ID
     * @param pageNum 页码
     * @param pageSize 页大小
     * @return 用户公告列表
     */
    IPage<NoticeResult> getUserNotices(Long userId, Integer pageNum, Integer pageSize);

    /**
     * 标记公告为已读
     *
     * @param noticeId 公告ID
     * @param userId 用户ID
     * @return 是否成功
     */
    Boolean markNoticeAsRead(Long noticeId, Long userId);

    /**
     * 批量标记公告为已读
     *
     * @param noticeIds 公告ID列表
     * @param userId 用户ID
     * @return 是否成功
     */
    Boolean markNoticesAsRead(List<Long> noticeIds, Long userId);

    /**
     * 获取公告的接收用户列表
     *
     * @param noticeId 公告ID
     * @return 用户ID列表
     */
    List<Long> getNoticeReceivers(Long noticeId);
}
