package com.hssystem.vo.system;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@ApiModel(value="BasicConfigVO对象", description="基本配置信息")
@Data
public class StationConfigVO {

    private String radio;

    private Double longitude;

    private Double latitude;

    private Integer da0Antenna;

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
