package com.tylin.saas.system.domain.param.notice;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;

@Data
@Schema(description = "公告参数基类")
public class NoticeParam implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "公告标题", example = "系统维护通知")
    @NotBlank(message = "公告标题不能为空")
    @Length(min = 1, max = 100, message = "公告标题长度必须在1-100个字符之间")
    private String title;

    @Schema(description = "公告内容", example = "系统将于今晚24:00进行维护升级")
    @NotBlank(message = "公告内容不能为空")
    @Length(min = 1, max = 1000, message = "公告内容长度必须在1-1000个字符之间")
    private String content;

    @Schema(description = "公告类型：system-系统公告,alert-预警公告,warning-警告公告,info-信息公告", example = "system")
    @NotBlank(message = "公告类型不能为空")
    private String type;

    @Schema(description = "公告级别：0-普通,1-重要,2-紧急", example = "1")
    @NotNull(message = "公告级别不能为空")
    private Integer level;

    @Schema(description = "发送人", example = "admin")
    @NotBlank(message = "发送人不能为空")
    @Length(max = 50, message = "发送人长度不能超过50个字符")
    private String sender;

    @Schema(description = "范围类型(1:全部 2:按角色 3:按组织架构 4:指定用户)", example = "1")
    @NotNull(message = "范围类型不能为空")
    private Integer scopeType;

    @Schema(description = "范围code集合(JSON格式存储多个code)", example = "[\"ADMIN\", \"MANAGER\"]")
    private String scopeCodes;
}
