package com.hssystem.common.kafka.model;

import io.swagger.annotations.ApiModel;
import lombok.Data;

@ApiModel(value="ChipInfo对象", description="芯片信息")
@Data
public class ChipInfo {
    /**
     * 芯片ID 名称  D2000 7045 VU13P Total
     */
    private String chipId;

    /**
     * 芯片温度
     */
    private double temperature;

    /**
     * 芯片主电压
     */
    private double voltage;
}