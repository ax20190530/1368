package com.hssystem.dto.bgan;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@ApiModel(value="MessageViewDTO对象", description="")
@Data
public class StrictControlDTO {

    @ApiModelProperty(value = "页号")
    private Integer pageNum;

    @ApiModelProperty(value = "页数")
    private Integer pageSize;

    @ApiModelProperty(value = "0:IMSI  1:IMEI  2: callnumber")
    private List<Integer> controlType;

    @ApiModelProperty(value = "严控内容")
    private String controlContent;

    @ApiModelProperty(value = "严控等级")
    private List<Integer> importantLevel;

    @ApiModelProperty(value = "开始时间")
    private String startTime;

    @ApiModelProperty(value = "结束时间")
    private String endTime;

    @ApiModelProperty(value = "备注信息")
    private String details;

    @ApiModelProperty(value = "启用状态")
    private List<Integer> status;

}
