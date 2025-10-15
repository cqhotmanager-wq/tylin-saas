package com.tylin.saas.system.domain.converter;

import com.tylin.saas.system.domain.entity.Log;
import com.tylin.saas.system.domain.result.log.LogResult;
import org.springframework.beans.BeanUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 日志转换器
 *
 * @author reagan
 * @since 2025-01-27
 */
public class LogConverter {

    /**
     * 实体转结果
     *
     * @param log 日志实体
     * @return 日志结果
     */
    public static LogResult toResult(Log log) {
        if (log == null) {
            return null;
        }
        LogResult result = new LogResult();
        BeanUtils.copyProperties(log, result);
        return result;
    }

    /**
     * 实体列表转结果列表
     *
     * @param logList 日志实体列表
     * @return 日志结果列表
     */
    public static List<LogResult> toResultList(List<Log> logList) {
        if (logList == null) {
            return null;
        }
        return logList.stream()
                .map(LogConverter::toResult)
                .collect(Collectors.toList());
    }
}
