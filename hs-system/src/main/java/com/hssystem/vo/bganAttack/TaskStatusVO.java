package com.hssystem.vo.bganAttack;

import io.swagger.annotations.ApiModel;
import lombok.Data;

@ApiModel(value="TaskStatisticalInfoVO", description="")
@Data
public class TaskStatusVO {

    private String taskId;

    private Integer status;

    private String statusLabel;

}
