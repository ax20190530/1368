package com.hssystem.common.kafka.model;

import com.alibaba.fastjson.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@ApiModel(value="功率控制")
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class StationConfig {

    @ApiModelProperty(value = "ad0TotalAttenuation")
    @JSONField(name = "ad0TotalAttenuation")
    private Integer ad0TotalAttenuation;

    @ApiModelProperty(value = "ad1TotalAttenuation")
    @JSONField(name = "ad1TotalAttenuation")
    private Integer ad1TotalAttenuation;

    @ApiModelProperty(value = "da0TotalAttenuation")
    @JSONField(name = "da0TotalAttenuation")
    private Integer da0TotalAttenuation;

    @ApiModelProperty(value = "da1TotalAttenuation")
    @JSONField(name = "da1TotalAttenuation")
    private Integer da1TotalAttenuation;

}
