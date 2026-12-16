package com.hssystem.dto.bganAttack;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@ApiModel(value="TaskDTO对象", description="")
@Data
public class TaskDTO {

    @ApiModelProperty(value = "任务ID列表")
    private List<String> taskIds;

}
