package com.hssystem.common.kafka.model;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class FFTConfig {

    @ApiModelProperty(value = "0代表AD0，1代表AD1")
    private Integer fftChannel;

    public FFTConfig(){

    }

    public FFTConfig(Integer fftChannel){
        this.fftChannel = fftChannel;
    }

}
