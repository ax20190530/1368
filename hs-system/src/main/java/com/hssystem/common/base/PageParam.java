package com.hssystem.common.base;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@ApiModel(value="PageParam对象", description="分页参数信息")
@Data
public class PageParam {

    @ApiModelProperty(value = "页号")
    private Integer pageNum;

    @ApiModelProperty(value = "页数")
    private Integer pageSize;
}
