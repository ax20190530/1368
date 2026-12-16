package com.hssystem.dto.bganAttack;

import com.alibaba.fastjson.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@ApiModel(value = "AdsorptionUserDTO", description = "Ⅱ型模式启动时配置的吸附用户信息")
@Data
public class AdsorptionUserDTO {

    @ApiModelProperty(value = "IP")
    private String ipv4Address;

    private String ipv4AddressGateware;

    private String primaryDNSServerAddress;

    private String secondaryDNSServerAddress;

    @ApiModelProperty(value = "IMSI")
    private String imsi;

    @ApiModelProperty(value = "是否能发短信")
    private Integer allowSMS;

    @ApiModelProperty(value = "是否能打电话")
    private Integer allowCall;

    @ApiModelProperty(value = "是否能上网")
    private Integer allowIp;

    @ApiModelProperty(value = "imsiKeyKi")
    private String imsiKeyKi;

    @ApiModelProperty(value = "imsiKeyOpc")
    private String imsiKeyOpc;

    public AdsorptionUserDTO(){

    }

    public AdsorptionUserDTO(String imsi,String imsiKeyKi,String imsiKeyOpc){
        this.imsi = imsi;
        this.imsiKeyKi = imsiKeyKi;
        this.imsiKeyOpc = imsiKeyOpc;
        this.allowSMS = 1;
        this.allowCall = 1;
        this.allowIp = 1;

    }

}