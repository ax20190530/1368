package com.hssystem.dto.bganAttack;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@ApiModel(value="AttackSignalDataDTO对象", description="")
@Data
public class AttackSignalDataDTO {

    @ApiModelProperty(value = "任务编号")
    private String taskId;

    public AttackSignalDataDTO(){}

    public AttackSignalDataDTO(String taskId){
        this.taskId = taskId;
    }

}
