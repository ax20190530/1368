package com.hssystem.dto.bgan;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@ApiModel(value="MessageViewDTO对象", description="")
@Data
public class MessageViewDTO {

    @ApiModelProperty(value = "页号")
    private Integer pageNum;

    @ApiModelProperty(value = "页数")
    private Integer pageSize;

    @ApiModelProperty(value = "IMSI信息 The IMSI shall not exceed 15 digits and the IMEI is composed of 15 digits, the IMEISV is 16 digits")
    private String imsi;

    @ApiModelProperty(value = "IMEI信息")
    private String imei;

    @ApiModelProperty(value = "建链时间")
    private String startTime;

    @ApiModelProperty(value = "拆链时间 报文组报结束时间: 年-月-日 时:分:秒“2023-07-24 16:35:43” ")
    private String endTime;

    @ApiModelProperty(value = "持续开始时间")
    private Integer startDuration;

    @ApiModelProperty(value = "持续结束时间")
    private Integer endDuration;

    @ApiModelProperty(value = "类型列表")
    private List<Integer> serviceCode;

    @ApiModelProperty(value = "呼叫方向“0”：岸->船 to-UE direction“1”：船->岸from-UE direction“2”：方向未知 ")
    private List<Integer> callDirection;

    @ApiModelProperty(value = "主叫用户号码")
    private String callerNumber;

    @ApiModelProperty(value = "被叫用户号码")
    private String calledNumber;
    @ApiModelProperty(value = "ptmsi")
    private String ptmsi;


    @ApiModelProperty(value = "IP地址")
    private String pdpAddress;

    @ApiModelProperty(value = "波束号集合")
    private List<Integer> spotBeamIdList;


}
