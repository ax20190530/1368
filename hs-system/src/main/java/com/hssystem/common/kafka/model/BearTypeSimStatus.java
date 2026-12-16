package com.hssystem.common.kafka.model;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@ApiModel(value="BearTypeSimStatus对象", description="根据载荷类型发射调试状态信息")
@Data
public class BearTypeSimStatus {
    /**
     * 状态
     * 0：停止
     * 1：运行中
     */
    @ApiModelProperty(value = "status")
    private Integer status;

    /**
     * 0：接收发送指令相应
     * 其他值为发射数据总次数
     */
    @ApiModelProperty(value = "sendCount")
    private Integer sendCount;

    /**
     * 发射通道号 0~3
     */
    @ApiModelProperty(value = "channelNo")
    private Integer channelNo;

    /**
     * 发送id
     */
    @ApiModelProperty(value = "id")
    private long id;
}
