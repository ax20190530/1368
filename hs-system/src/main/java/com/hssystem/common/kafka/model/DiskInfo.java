package com.hssystem.common.kafka.model;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@ApiModel(value="DiskInfo对象", description="磁盘信息")
@Data
public class DiskInfo {
    /**
     * 磁盘路径
     */
    @ApiModelProperty(value = "diskPath")
    private String diskPath;

    /**
     * 磁盘总大小 单位K
     */
    @ApiModelProperty(value = "diskSize")
    private Integer diskSize;

    /**
     * 可用空间大小 单位K
     */
    @ApiModelProperty(value = "availableSize")
    private Integer availableSize;

    /**
     * 已使用大小
     */
    @ApiModelProperty(value = "usedSize")
    private Integer usedSize;

}
