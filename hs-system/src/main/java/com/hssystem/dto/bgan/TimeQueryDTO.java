package com.hssystem.dto.bgan;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


@Data
public class TimeQueryDTO {

    @ApiModelProperty(value = "开始时间")
    private String beginTime;
    @ApiModelProperty(value = "开始时间")
    private String endTime;
}
