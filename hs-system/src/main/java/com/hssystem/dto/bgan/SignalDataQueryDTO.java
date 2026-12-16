package com.hssystem.dto.bgan;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@ApiModel(value="SignalDataDTO对象", description="")
@Data
public class SignalDataQueryDTO {

    @ApiModelProperty(value = "页号")
    private Integer pageNum;

    @ApiModelProperty(value = "页数")
    private Integer pageSize;

    @ApiModelProperty(value = "用户ID")
    private String userId;

    @ApiModelProperty(value = "IMSI信息 The IMSI shall not exceed 15 digits and the IMEI is composed of 15 digits, the IMEISV is 16 digits")
//    private List<String> imsiList;
    private String imsi;

    @ApiModelProperty(value = "IMEI信息")
    private String imei;

    @ApiModelProperty(value = "Ip地址")
    private String pdpAddress;

    @ApiModelProperty(value = "开始时间")
    private String startTime;

    @ApiModelProperty(value = "结束时间")
    private String endTime;

    @ApiModelProperty(value = "信令方向")
    private List<Integer> signalDirection;

    @ApiModelProperty(value = "主叫用户号码")
    private String callerNumber;

    @ApiModelProperty(value = "被叫用户号码")
    private String calledNumber;
    @ApiModelProperty(value = "分组临时移动用户识别号")
    private List<String> ptmsiList;
    @ApiModelProperty(value = "tbcnid")
    private List<String> tbcnidList;

    @ApiModelProperty(value = "波束号集合")
    private List<Integer> spotBeamIdList;

}
