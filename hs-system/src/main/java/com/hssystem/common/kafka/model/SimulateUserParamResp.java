package com.hssystem.common.kafka.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class SimulateUserParamResp {

    @ApiModelProperty(value = "imsi号")
    private String imsi;

    @ApiModelProperty(value = "对密钥KI使用AES加密后的密文")
    private String imsiKeyKi;

    @ApiModelProperty(value = "对密钥OPC使用AES加密后的密文")
    private String imsiKeyOpc;

    @ApiModelProperty(value = "注册权限")
    @TableField(exist = false)
    private Boolean allowRegister = true;

    @ApiModelProperty(value = "短信权限")
    @TableField(exist = false)
    @JsonProperty("allowSMS")
    private Boolean allowSMS = true;

    @ApiModelProperty(value = "电话权限")
    @TableField(exist = false)
    private Boolean allowCall = true;

    @ApiModelProperty(value = "上网权限")
    @TableField(exist = false)
    private Boolean allowIp = true;

}
