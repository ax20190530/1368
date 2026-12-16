package com.hssystem.common.kafka.model;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@ApiModel(value="Record结构")
@Data
public class RecordStructure {

    @ApiModelProperty(value = "payloadType")
    private Integer payloadType;

    @ApiModelProperty(value = "sendTime")
    private  Long sendTime;

    @ApiModelProperty(value = "serialNum")
    private Integer serialNum;

    @ApiModelProperty(value = "data")
    private Object data;

}
