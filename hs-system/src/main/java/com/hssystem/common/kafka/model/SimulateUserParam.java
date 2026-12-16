package com.hssystem.common.kafka.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class SimulateUserParam {

    @ApiModelProperty(value = "imsi")
    private String imsi;

//    @ApiModelProperty(value = "imei")
//    private String imei;

}
