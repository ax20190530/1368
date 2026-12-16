package com.hssystem.common.kafka.model;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@ApiModel(value="Ⅰ型攻击任务下发服务")
@Data
public class Task1Config {

    @ApiModelProperty(value = "taskId")
    private String taskId;

    @ApiModelProperty(value = "start")
    private Integer start;

    @ApiModelProperty(value = "imsi")
    private String imsi;

    @ApiModelProperty(value = "sid")
    private Integer sid;

    @ApiModelProperty(value = "latitude")
    private Double altitude;

    @ApiModelProperty(value = "tbcnid")
    private Integer tbcnid;

    @ApiModelProperty(value = "spotBeamId")
    private Integer spotBeamId;

    @ApiModelProperty(value = "interferenceTime")
    private Integer interferenceTime;

    @ApiModelProperty(value = "interferenceChannel")
    private Integer interferenceChannel;
}
