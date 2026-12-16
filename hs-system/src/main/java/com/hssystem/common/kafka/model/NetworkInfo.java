package com.hssystem.common.kafka.model;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@ApiModel(value="NetworkInfo对象", description="网卡信息")
@Data
public class NetworkInfo {
    /**
     * 网卡名称
     */
    @ApiModelProperty(value = "name")
    private String name;

    /**
     * IPv4 地址
     */
    @ApiModelProperty(value = "ip")
    private String ip;

    /**
     * MAC 地址
     */
    @ApiModelProperty(value = "mac")
    private String mac;

    /**
     * 子网掩码
     */
    @ApiModelProperty(value = "netmask")
    private String netmask;

    /**
     * 网卡接收数据总流量 单位byte
     */
    @ApiModelProperty(value = "rxBytes")
    private long rxBytes;

    /**
     * 网卡发送数据总流量 单位byte
     */
    @ApiModelProperty(value = "txBytes")
    private long txBytes;

    /**
     * 网卡下行速率
     */
    @ApiModelProperty(value = "rxRate")
    private double rxRate;

    /**
     * 网卡上行速率
     */
    @ApiModelProperty(value = "txRate")
    private double txRate;


}
