package com.hssystem.common.kafka.model;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@ApiModel(value="Kafka生产者对象")
@Data
public class Producer {

    @ApiModelProperty(value = "topic")
    private String topic;

    @ApiModelProperty(value = "key")
    private String key;

    @ApiModelProperty(value = "message")
    private String message;

}
