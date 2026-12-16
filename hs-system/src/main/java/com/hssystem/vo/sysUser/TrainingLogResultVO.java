package com.hssystem.vo.sysUser;


import com.hssystem.model.sysUser.SysLog;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class TrainingLogResultVO {

    @ApiModelProperty(value = "训练日志分析结论")
    private String trainingModelResult;
    @ApiModelProperty(value = "设备状态日志分析结论")
    private String facilityResult;
    private List<SysLog> errorLogs;
}
