package com.hssystem.common.kafka.model;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@ApiModel(value="CpuCoreInfo对象", description="CPU核信息")
@Data
public class CpuCoreInfo {
    /**
     * 硬件终端请求率
     */
    @ApiModelProperty(value = "hardwareIRQRate")
    private double hardwareIRQRate;

    /**
     * 空闲率
     */
    @ApiModelProperty(value = "idleRate")
    private double idleRate;

    /**
     * 指定优先进程占用率
     */
    @ApiModelProperty(value = "niRate")
    private double niRate;

    /**
     * 软件中断率
     */
    @ApiModelProperty(value = "softwareInterruptsRate")
    private double softwareInterruptsRate;

    /**
     * 系统内核使用率
     */
    @ApiModelProperty(value = "sysRate")
    private double sysRate;

    /**
     * 用户使用率
     */
    @ApiModelProperty(value = "userRate")
    private double userRate;
    /**
     * 虚拟机CPU使用率
     */
    @ApiModelProperty(value = "virtualRate")
    private double virtualRate;

    /**
     * IO等待使用率
     */
    @ApiModelProperty(value = "waitRate")
    private double waitRate;

}
