package com.hssystem.common.kafka.model;

import com.alibaba.fastjson.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;


@ApiModel(value="载荷类型数据发送", description="载荷生成能力验证")
@Data
public class BearTypeDataSendInfo {
    /**
     * 是否发送数据 0：停止  1：发送
     */
    @ApiModelProperty(value = "startSendData")
    private Integer startSendData;
    /**
     * 载荷类型
     */
    @ApiModelProperty(value = "bearType")
    private Integer bearType;

    @ApiModelProperty(value = "载荷类型为反向时，传值二选一（0-LBB/FBB、1-SBB）")
    private Integer sbbFlag;

    /**
     * 发送频点 单位Hz
     */
    @ApiModelProperty(value = "freq")
    private Integer freq;

    /**
     * direction
     */
    @ApiModelProperty(value = "direction")
    private Integer direction;  // 0: 前向 1： 反向

    /**
     * fec数据 id
     */
    @JSONField(name = "FECDataId")
    @JsonProperty("FECDataId")
    @ApiModelProperty(value = "FECDataId")
    private Integer FECDataId;

    /**
     * fec数据
     */
    @JSONField(name = "FECDataList")
    @JsonProperty("FECDataList")
    @ApiModelProperty(value = "FECDataList")
    private List<FECData> FECDataList;


    /**
     * 任务id
     */
    private long id;
}

