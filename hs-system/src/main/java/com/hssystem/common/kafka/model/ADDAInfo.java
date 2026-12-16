package com.hssystem.common.kafka.model;

import io.swagger.annotations.ApiModel;
import lombok.Data;

@ApiModel(value="ChipInfo对象", description="芯片信息")
@Data
public class ADDAInfo {

    private Integer ad0da0Status;

    private Integer ad1da1Status;

}