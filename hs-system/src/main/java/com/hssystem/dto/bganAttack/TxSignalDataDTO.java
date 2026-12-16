package com.hssystem.dto.bganAttack;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@ApiModel(value="TxSignalDataDTO对象", description="")
@Data
public class TxSignalDataDTO {

    @ApiModelProperty(value = "任务编号")
    private String taskId;

}
