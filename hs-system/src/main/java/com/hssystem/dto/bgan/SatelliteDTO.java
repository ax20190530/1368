package com.hssystem.dto.bgan;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

@ApiModel(value="SatelliteDTO对象", description="")
@Data
public class SatelliteDTO {

    @ApiModelProperty(value = "卫星号")
    private Integer satelliteId;

    @ApiModelProperty(value = "系统类型 B:BGAN")
    private String systemType;

    @ApiModelProperty(value = "最后更新时间")
    private Date lastTime;

}
