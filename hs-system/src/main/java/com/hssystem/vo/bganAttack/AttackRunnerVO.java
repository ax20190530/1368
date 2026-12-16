package com.hssystem.vo.bganAttack;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@ApiModel(value="AttackRunnerVO", description="")
@Data
public class AttackRunnerVO implements Serializable {

    @ApiModelProperty(value = "攻击运行ID")
    private String runnerId;

    @ApiModelProperty(value = "卫星ID")
    private Integer satelliteId;

    @ApiModelProperty(value = "卫星名称")
    private String satelliteName;

    @ApiModelProperty(value = "全球波束 Ⅲ型启动需要")
    private Integer globalFreq;

    @ApiModelProperty(value = "卫星位置 Ⅲ型启动需要")
    private Double sateLocation;

    @ApiModelProperty(value = "运行状态")
    private Integer status;

    @ApiModelProperty(value = "运行状态标记")
    private String statusLabel;

    @ApiModelProperty(value = "运行时间（单位：毫秒）")
    private Long runningTime;
}
