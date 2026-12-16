package com.hssystem.vo.system;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

@ApiModel(value="FPGAProcessInfoVO对象", description="FPGA载荷通道配置信息")
@Data
public class FPGAProcessInfoVO {
    @ApiModelProperty(value = "版本号")
    private String version;

    @ApiModelProperty(value = "详细信息")
    private String details;

    @ApiModelProperty(value = "通道信息列表")
    private List<ChannelInfoVO> channelList;

    @ApiModelProperty(value="文件路径")
    private String filePath;


    @ApiModelProperty(value="sys_fpga_channel_config表主键ID")
    @NotNull
    private Integer id;

    @NotEmpty
    private String name;
}
