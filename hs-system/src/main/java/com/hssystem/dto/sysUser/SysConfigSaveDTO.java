package com.hssystem.dto.sysUser;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import java.util.Date;

@Data
public class SysConfigSaveDTO {

    private static final long serialVersionUID=1L;

    @ApiModelProperty(value = "主键id")
    private Long id;
    @ApiModelProperty(value = "配置")
    @NotEmpty(message = "配置值不能为空")
    private String configKey;
    @ApiModelProperty(value = "配置信息")
    private String configValue;
    @ApiModelProperty(value = "更新时间")
    private Date updateTime;
    @ApiModelProperty(value = "描述")
    private String details;
}
