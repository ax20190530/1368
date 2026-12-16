package com.hssystem.dto.bgan;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class RegionalRegisterFreqDTO {

    @ApiModelProperty(value = "卫星号")
    private Integer satelliteId;

    @ApiModelProperty(value = "波束号")
    private Integer spotBeamId;

    @ApiModelProperty(value = "宽点波束编号列表")
    List<Integer> spotBeamIdList;

}
