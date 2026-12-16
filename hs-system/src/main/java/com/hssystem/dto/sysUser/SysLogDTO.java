package com.hssystem.dto.sysUser;

import com.hssystem.common.base.PageParam;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
import java.util.List;

@ApiModel(value="SysLogDTO对象", description="系统日志")
@Data
public class SysLogDTO extends PageParam {

    @ApiModelProperty(value = "开始时间")
    private Date startTime;

    @ApiModelProperty(value = "结束时间")
    private Date endTime;

    @ApiModelProperty(value = "服务模块")
    private List<Integer> modular;

    @ApiModelProperty(value = "级别")
    private List<String> level;

    @ApiModelProperty(value = "日志内容")
    private String message;

    @ApiModelProperty(value = "异常内容")
    private String exception;
}
