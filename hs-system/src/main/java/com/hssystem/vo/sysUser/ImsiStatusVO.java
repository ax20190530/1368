package com.hssystem.vo.sysUser;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ImsiStatusVO {

    @ApiModelProperty(value = "imsi")
    private String imsi;
    @ApiModelProperty(value = "状态（1-正常，0-离线）")
    private Integer status;
    private String details;
}
