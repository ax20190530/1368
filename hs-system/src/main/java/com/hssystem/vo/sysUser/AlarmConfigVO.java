package com.hssystem.vo.sysUser;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@ApiModel(value="AlarmConfigVO对象", description="告警配置信息")
@Data
public class AlarmConfigVO {

    /**
     * 单位是 GB
     */
    @ApiModelProperty(value = "磁盘")
    private double disk;

    /**
     * 单位是 摄氏度
     */
    @ApiModelProperty(value = "温度")
    private double temperature;

    /**
     * cpu使用百分比
     */
    @ApiModelProperty(value = "CPU")
    private double cpu;

    /**
     * 内存使用百分比
     */
    @ApiModelProperty(value = "内存")
    private double mem;
}
