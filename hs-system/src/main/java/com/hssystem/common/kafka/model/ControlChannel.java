package com.hssystem.common.kafka.model;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@ApiModel(value="控守通道下发")
@Data
public class ControlChannel {

    @ApiModelProperty(value = "channalNo")
    private Integer channalNo;

    @ApiModelProperty(value = "frequency")
    private Integer frequency;

    @ApiModelProperty(value = "daopu")
    private Integer daopu;

    @ApiModelProperty(value = "gain")
    private Integer gain;

    @JSONField(name = "ADChannalNo")
    @ApiModelProperty(value = "ADChannalNo")
    private Integer ADChannalNo;

    @ApiModelProperty(value = "beamId")
    private Integer beamId;

    @ApiModelProperty(value = "bearType")
    private Integer bearType;

    @ApiModelProperty(value = "priority")
    private Integer priority;


    @ApiModelProperty(value = "误码率")
    private Double errBitRate;
    @ApiModelProperty(value = "误帧率")
    private Double errFECRate;
    @ApiModelProperty(value = "帧计数")
    private Integer fecNum;

}
