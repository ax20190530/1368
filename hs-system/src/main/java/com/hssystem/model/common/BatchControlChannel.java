package com.hssystem.model.common;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class BatchControlChannel {

    @ApiModelProperty(value = "startChannelNo")
    private Integer startChannelNo;

    @ApiModelProperty(value = "bearType")
    private Integer bearType;

    @ApiModelProperty(value = "frequency")
    private Integer frequency;

    @ApiModelProperty(value = "channelNum")
    private Integer channelNum;
}
