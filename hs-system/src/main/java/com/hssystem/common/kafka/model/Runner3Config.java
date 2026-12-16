package com.hssystem.common.kafka.model;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@ApiModel(value="Ⅲ型模式启动服务")
@Data
public class Runner3Config {

    private Integer globalFreq;

    private Double sateLocation;

    private Integer satelliteId;

}
