package com.hssystem.common.kafka.model;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@ApiModel(value="Ⅱ型攻击任务下发服务")
@Data
public class Task2Config {

    @ApiModelProperty(value = "taskId")
    private String taskId;

    @ApiModelProperty(value = "start")
    private Integer start;

    private String imsi;

    @ApiModelProperty(value = "satelliteSimulateTaskType")
    private Integer satelliteSimulateTaskType;

    @ApiModelProperty(value = "smsSendNumType")
    private Integer smsSendNumType;

    @ApiModelProperty(value = "smsSendNumberPlanId")
    private Integer smsSendNumberPlanId;

    @ApiModelProperty(value = "smsSendTime")
    private String smsSendTime;

    @ApiModelProperty(value = "smsSendTime")
    private String smsMsg;

    @ApiModelProperty(value = "smsTheOtherSideNum")
    private String smsTheOtherSideNum;

    @ApiModelProperty(value = "smsServiceCenterNum")
    private String smsServiceCenterNum;

    @ApiModelProperty(value = "callingPhoneNum")
    private String callingPhoneNum;

    @ApiModelProperty(value = "callingPhoneNum")
    private Integer fwdBearType;

    @ApiModelProperty(value = "fwdInterferenceFrequency")
    private Integer fwdInterferenceFrequency;

}
