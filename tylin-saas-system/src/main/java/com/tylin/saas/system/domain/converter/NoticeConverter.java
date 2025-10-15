package com.tylin.saas.system.domain.converter;

import cn.hutool.core.bean.BeanUtil;
import com.tylin.saas.system.domain.entity.Notice;
import com.tylin.saas.system.domain.param.notice.NoticeCreateParam;
import com.tylin.saas.system.domain.param.notice.NoticeUpdateParam;
import com.tylin.saas.system.domain.result.notice.NoticeDetailResult;
import com.tylin.saas.system.domain.result.notice.NoticeResult;

import java.util.List;
import java.util.stream.Collectors;

public class NoticeConverter {

    // Param -> Entity
    public static Notice toEntity(NoticeCreateParam param) {
        if (param == null) {
            return null;
        }
        Notice notice = new Notice();
        BeanUtil.copyProperties(param, notice);
        return notice;
    }
    
    public static Notice toEntity(NoticeUpdateParam param) {
        if (param == null) {
            return null;
        }
        Notice notice = new Notice();
        BeanUtil.copyProperties(param, notice);
        return notice;
    }

    // Entity -> Result
    public static NoticeResult toResult(Notice notice) {
        if (notice == null) {
            return null;
        }
        NoticeResult result = new NoticeResult();
        BeanUtil.copyProperties(notice, result);
        return result;
    }
    
    public static NoticeDetailResult toDetailResult(Notice notice) {
        if (notice == null) {
            return null;
        }
        NoticeDetailResult result = new NoticeDetailResult();
        BeanUtil.copyProperties(notice, result);
        return result;
    }

    // List转换
    public static List<NoticeResult> toResultList(List<Notice> notices) {
        if ( notices == null) {
            return null;
        }
        return notices.stream()
                .map(NoticeConverter::toResult)
                .collect(Collectors.toList());
    }
}
