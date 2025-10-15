package com.tylin.saas.storage.mapper;

import com.tylin.saas.storage.domain.entity.Attachment;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 * 附件表 Mapper 接口
 * </p>
 *
 * @author reagan
 * @since 2025-01-27
 */
@Mapper
public interface AttachmentMapper extends BaseMapper<Attachment> {

}
