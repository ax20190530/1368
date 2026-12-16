package com.hssystem.common.kafka.model;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@ApiModel(value="Ⅰ型攻击任务下发")
@Data
public class SendTask {

    @ApiModelProperty(value = "attackRunnerId")
    private String attackRunnerId;

    @ApiModelProperty(value = "attackRunnerType")
    private Integer attackRunnerType;

    @JSONField(name = "TaskConfig")
    @ApiModelProperty(value = "TaskConfig")
    private Object TaskConfig;

}
