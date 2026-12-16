package com.hssystem.common.kafka.model;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@ApiModel(value="Ⅰ型模式启动服务")
@Data
public class Runner1Config {

    private Integer globalFreq;

    private Double sateLocation;

    private Integer satelliteId;

    private Double longitude;

    private Double latitude;

    private Double altitude;


}
