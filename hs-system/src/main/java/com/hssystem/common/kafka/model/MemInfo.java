package com.hssystem.common.kafka.model;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@ApiModel(value="MemInfo对象", description="内存信息")
@Data
public class MemInfo {
    /**
     * 内存总大小 单位K
     */
    @ApiModelProperty(value = "totalSize")
    private Integer totalSize;

    /**
     * 可用大小 单位K
     */
    @ApiModelProperty(value = "availableSize")
    private Integer availableSize;

    /**
     * 已使用大小 单位K
     */
    @ApiModelProperty(value = "usedSize")
    private Integer usedSize;

}
