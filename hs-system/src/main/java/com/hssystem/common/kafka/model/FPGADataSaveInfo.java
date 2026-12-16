package com.hssystem.common.kafka.model;

import com.hssystem.dto.system.DataInfo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;


@ApiModel(value="FPGADataSaveInfo对象", description="FPGA 数据存盘")
@Data
public class FPGADataSaveInfo {
    /**
     * 启停FPGA存盘指令
     * 0：停止采集
     * 1：开始采集
     */
    @ApiModelProperty(value = "startSaveData")
    boolean startSaveData;

    /**
     * 文件存储路径
     */
    @ApiModelProperty(value = "dataFolder")
    private String dataFolder;

    /**
     * 采集通道信息
     */
    @ApiModelProperty(value = "dataInfoList")
    private List<DataInfo> dataInfoList;
}
