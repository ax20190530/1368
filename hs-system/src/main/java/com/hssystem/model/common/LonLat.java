package com.hssystem.model.common;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class LonLat {

    @ApiModelProperty(value = "longitude")
    private Double longitude;

    @ApiModelProperty(value = "latitude")
    private Double latitude;
}
