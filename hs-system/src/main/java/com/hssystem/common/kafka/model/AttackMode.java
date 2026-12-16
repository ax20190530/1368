package com.hssystem.common.kafka.model;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@ApiModel(value="攻击模式任务下发")
@Data
public class AttackMode {

    @ApiModelProperty(value = "attackRunnerId")
    private String attackRunnerId;

    @ApiModelProperty(value = "start")
    private Integer start;

    @ApiModelProperty(value = "attackRunnerType")
    private Integer attackRunnerType;

    @ApiModelProperty(value = "config")
    private Object config;

}
