package com.hssystem.vo.bgan;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class TargetLocalVO {
    @ApiModelProperty(value = "用户ID")
    private String userId;
    @ApiModelProperty(value = "当前点波束号")
    private Integer spotBeamId;
    @ApiModelProperty(value = "PDP地址")
    private String pdpAddress;
    @ApiModelProperty(value = "经度 最长32位，由1位符号位、3位整数位、小数点、若干位小数位构成，位于西经时符号采用“-”，东经时为空。")
    private Double longitude;
    @ApiModelProperty(value = "纬度 最长32位，由1位符号位、3位整数位、小数点、若干位小数位构成，位于南纬时符号采用“-”，北纬时为空。")
    private Double latitude;
    @ApiModelProperty(value = "BGAN终端类型")
    private Integer ueClass;
}
