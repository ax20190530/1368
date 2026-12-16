package com.hssystem.dto.sysUser;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hssystem.common.base.PageParam;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

@Data
public class TrainingModeLogQueryDTO extends PageParam {

    @ApiModelProperty(value = "训练ID")
    private String trainingId;
//    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String beginTime;
//    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String endTime;
}
