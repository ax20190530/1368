package com.hssystem.dto.bganAttack;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@ApiModel(value="PageTaskDTO对象", description="")
@Data
public class PageTaskDTO {

    @ApiModelProperty(value = "页号")
    private Integer pageNum;

    @ApiModelProperty(value = "页数")
    private Integer pageSize;

    @ApiModelProperty(value = "imsi")
    private String imsi;

    @ApiModelProperty(value = "任务ID")
    private String taskId;

    @ApiModelProperty(value = "任务名称")
    private String name;

    @ApiModelProperty(value = "任务创建人")
    private String owner;

    @ApiModelProperty(value = "开始时间")
    private String startTime;

    @ApiModelProperty(value = "结束时间")
    private String endTime;

    @ApiModelProperty(value = "任务状态 ")
    private List<Integer> status;

    @ApiModelProperty(value = "任务类型 1:  前向链路信号 2:  反向链路信号 3:  灵巧式干扰 4：软卫星系统初始化 5：注册 6：短信 7：电话 8：上网 9： 位置更新")
    private List<Integer> taskTypeId;

    @ApiModelProperty(value = "收发设备工作模式  1： I型 灵巧式  2：软卫星 3： 软终端")
    private List<Integer> workingMode;

    @ApiModelProperty(value = "训练模式：0-否，1-是")
    private Integer trainingMode;
}
