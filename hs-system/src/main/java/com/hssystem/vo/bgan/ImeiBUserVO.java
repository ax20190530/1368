package com.hssystem.vo.bgan;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
public class ImeiBUserVO implements Serializable {

    @ApiModelProperty(value = "imsi")
    private String imei;
    @ApiModelProperty(value = "imeisv")
    private String imeisv;
    @ApiModelProperty(value = "B用户ID")
    private String bUserId;
    @ApiModelProperty(value = "B用户名称")
    @JsonProperty("bUserName")
    private String bUserName;
    @ApiModelProperty(value = "B用户描述")
    @JsonProperty("bUserDescription")
    private String bUserDescription;
    @ApiModelProperty(value = "B用户国家")
    @JsonProperty("bUserCountry")
    private String bUserCountry;
}
