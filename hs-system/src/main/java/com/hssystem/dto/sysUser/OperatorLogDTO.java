package com.hssystem.dto.sysUser;

import com.hssystem.common.base.PageParam;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
import java.util.List;

@ApiModel(value="OperatorLogDTO对象", description="操作日志")
@Data
public class OperatorLogDTO extends PageParam {

    @ApiModelProperty(value = "开始时间")
    private String startTime;

    @ApiModelProperty(value = "结束时间")
    private String endTime;

    @ApiModelProperty(value = "用户名")
    private String userName;

    @ApiModelProperty(value = "模块名称/菜单")
    private List<Integer> modular;

    @ApiModelProperty(value = "详情")
    private String operatorDetails;

    @ApiModelProperty(value = "结果")
    private Integer status;

    @ApiModelProperty(value = "工作模式: 0: 侦察模式")
    private Integer workingMode;

    @ApiModelProperty(value = "任务模式")
    private String taskType;

    @ApiModelProperty(value = "任务ID")
    private String taskId;

    @ApiModelProperty(value = "页号")
    private Integer pageNum;

    @ApiModelProperty(value = "页数")
    private Integer pageSize;
}
