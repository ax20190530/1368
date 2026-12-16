package com.hssystem.dto.bgan;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@ApiModel(value="TargetInfoDTO对象", description="")
@Data
public class TargetInfoDTO {

    @ApiModelProperty(value = "页号")
    private Integer pageNum;

    @ApiModelProperty(value = "页数")
    private Integer pageSize;

    private String targetName;

    @ApiModelProperty(value = "IMSI信息 The IMSI shall not exceed 15 digits and the IMEI is composed of 15 digits, the IMEISV is 16 digits")
    private String imsi;

    @ApiModelProperty(value = "IMEI信息")
    private String imei;

    private String callNumber;

    private String startTime;

    private String endTime;

    private String userId;

}
