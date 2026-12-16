package com.hssystem.common.kafka.model;

import com.alibaba.fastjson.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * FEC 数据
 */
@ApiModel(value="FECData", description="FEC数据")
@Data
public class FECData {
    /**
     * UW 类型
     */
    @JSONField(name = "UWType")
    @JsonProperty("UWType")
    @ApiModelProperty(value = "UWType")
    private Integer UWType;

    /**
     * FEC 数据内容
     */
    @JSONField(name = "FECDataContent")
    @JsonProperty("FECDataContent")
    @ApiModelProperty(value = "FECDataContent")
    private String FECDataContent;
}
