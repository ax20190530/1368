package com.hssystem.dto.bgan;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@ApiModel(value="TargetPositionDTO对象", description="")
@Data
public class TargetPositionDTO {

    @ApiModelProperty(value = "IMSI信息 The IMSI shall not exceed 15 digits and the IMEI is composed of 15 digits, the IMEISV is 16 digits")
    private String imsi;

    @ApiModelProperty(value = "imei")
    private String imei;

    @ApiModelProperty(value = "signalTbcnid")
    private String signalTempBcnid;

    @ApiModelProperty(value = "时间（单位：秒）")
    private Integer time;

}
