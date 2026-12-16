package com.hssystem.dto.system;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.hssystem.common.enums.FPGAProcessDataType;
import com.hssystem.common.serializer.FPGAProcessDataTypeSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class DataInfo{
    /**
     * 采集数据类型
     */
    @ApiModelProperty(value = "dataType")
    @JsonSerialize(using = FPGAProcessDataTypeSerializer.class)
    private FPGAProcessDataType dataType;

    /**
     * 采集数据通道列表
     */
    @ApiModelProperty(value = "channelNo")
    private List<Integer> channelNo;
}