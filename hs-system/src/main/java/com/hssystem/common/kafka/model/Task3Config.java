package com.hssystem.common.kafka.model;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@ApiModel(value="Ⅰ型攻击任务下发服务")
@Data
public class Task3Config {

    @ApiModelProperty(value = "taskId")
    private String taskId;

    @ApiModelProperty(value = "regionSid")
    private Integer regionSid;

    @ApiModelProperty(value = "regionalSpotBeamId")
    private Integer regionalSpotBeamId;

    @ApiModelProperty(value = "start")
    private Integer start;

    @ApiModelProperty(value = "globalFreq")
    private Integer globalFreq;

    @ApiModelProperty(value = "imsi")
    private String imsi;

    @ApiModelProperty(value = "imsiKeyKi")
    private String imsiKeyKi;

    @ApiModelProperty(value = "imsiKeyOpc")
    private String imsiKeyOpc;

    @ApiModelProperty(value = "longitude")
    private Double longitude;

    @ApiModelProperty(value = "latitude")
    private Double latitude;

    @ApiModelProperty(value = "altitude")
    private Double altitude;

    @ApiModelProperty(value = "mLongitude")
    private Double mLongitude;

    @ApiModelProperty(value = "mLatitude")
    private Double mLatitude;

    @ApiModelProperty(value = "IMEISV")
    private String imeisv;

    @ApiModelProperty(value = "simulateTaskType")
    private Integer simulateTaskType;

    @ApiModelProperty(value = "iaiVersion")
    private Integer iaiVersion;

    @JSONField(name = "ueClass")
    @ApiModelProperty(value = "ueClass")
    private Integer ueClass;

    @ApiModelProperty(value = "targetPhoneNum")
    private String targetPhoneNum;

    @ApiModelProperty(value = "shortMessageData")
    private String shortMessageData;

    @ApiModelProperty(value = "simulateTaskType")
    private String smsServiceCenterNum;

    @ApiModelProperty(value = "targetComputerIpAddr")
    private String targetComputerIpAddr;
}
