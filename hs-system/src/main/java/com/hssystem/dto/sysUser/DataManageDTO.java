package com.hssystem.dto.sysUser;


import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
public class DataManageDTO implements Serializable {

    @ApiModelProperty("报文数据保留时间（/天）")
    @Min(value = 1,message = "保存报文数据保留时间不能小于1天")
    @NotNull(message = "报文数据保留时间不能为空!")
    private Integer messageSaveTime;

    @ApiModelProperty("信令数据保存时间（/天）")
    @Min(value = 1,message = "保存信令数据时间不能小于1天")
    @NotNull(message = "信令数据保存时间不能为空!")
    private Integer signalSaveTime;

    @ApiModelProperty("攻击数据保存时间（/天）")
    @Min(value = 1,message = "保存攻击数据时间不能小于1天")
    @NotNull(message = "攻击数据保存时间不能为空!")
    private Integer attackSaveTime;

    @ApiModelProperty("日志数据数据保存时间（/天）")
    @Min(value = 1,message = "日志数据数据时间不能小于1天")
    @NotNull(message = "日志数据保存时间不能为空!")
    private Integer logSaveTime;

    @ApiModelProperty("是否启用，1-启用，0-否")
    @NotNull(message = "是否启用设置不能为空!")
    private Integer isUse;
}
