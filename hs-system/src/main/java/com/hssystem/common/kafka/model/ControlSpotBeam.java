package com.hssystem.common.kafka.model;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@ApiModel(value="控制波束下发")
@Data
public class ControlSpotBeam {

    @ApiModelProperty(value = "宽点波束")
    private List<Integer> regionalSpotBeamId;

    @ApiModelProperty(value = "窄点波束")
    private List<Integer> narrowSpotBeamId;

}
