package com.hssystem.vo.system;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@ApiModel(value="ChannelInfoVO对象", description="FPGA载荷通道信息")
@Data
public class ChannelInfoVO {
    @ApiModelProperty(value = "通道类型")
    private String type;

    @ApiModelProperty(value = "标签")
    private String label;

    @ApiModelProperty(value = "通道数量")
    private Integer count;
}
