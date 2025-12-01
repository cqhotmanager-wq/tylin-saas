package com.tylin.saas.system.mapper;

import com.tylin.saas.system.domain.entity.NoticeUser;
import com.mybatisflex.core.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 * 公告用户关联表 Mapper 接口
 * </p>
 *
 * @author reagan
 * @since 2025-09-12
 */
@Mapper
public interface NoticeUserMapper extends BaseMapper<NoticeUser> {

}
