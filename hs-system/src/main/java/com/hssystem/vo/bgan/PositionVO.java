package com.hssystem.vo.bgan;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

@Data
public class PositionVO {

    @ApiModelProperty(value = "BGAN终端类型")
    private Integer ueClassId;
    @ApiModelProperty(value = "IMSI信息 The IMSI shall not exceed 15 digits and the IMEI is composed of 15 digits, the IMEISV is 16 digits")
    private String imsi;
    @ApiModelProperty(value = "IMEI信息")
    private String imei;
    @ApiModelProperty(value = "GPS位置时间")
    private Date gpsTime;
    @ApiModelProperty(value = "最长32位，由1位符号位、3位整数位、小数点、若干位小数位构成，位于西经时符号采用“-”，东经时为空。")
    private Double longitude;
    @ApiModelProperty(value = "最长32位，由1位符号位、3位整数位、小数点、若干位小数位构成，位于南纬时符号采用“-”，北纬时为空。")
    private Double latitude;
}
