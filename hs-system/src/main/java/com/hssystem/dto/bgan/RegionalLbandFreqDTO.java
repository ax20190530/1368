package com.hssystem.dto.bgan;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

@Data
public class RegionalLbandFreqDTO {

    @ApiModelProperty(value = "卫星号")
    private Integer satelliteId;

}
