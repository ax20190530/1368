package com.hssystem.dto.system;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@ApiModel(value="DataCollectDTO对象", description="数据采集")
@Data
public class DataCollectDTO {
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

