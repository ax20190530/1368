package com.hssystem.model.common;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class AzimuthElevation {

    @ApiModelProperty(value = "方位角")
    private Double bearing;

    @ApiModelProperty(value = "俯仰角")
    private Double elevation;

}
