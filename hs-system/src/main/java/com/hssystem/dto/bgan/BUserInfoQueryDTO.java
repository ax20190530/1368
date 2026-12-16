package com.hssystem.dto.bgan;

import com.hssystem.common.base.PageParam;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class BUserInfoQueryDTO extends PageParam {

    @ApiModelProperty(value = "用户名称")
    private String name;
    @ApiModelProperty(value = "严控类型")
    private Integer importantLevel;
    @ApiModelProperty(value = "备注")
    private String description;
    @ApiModelProperty(value = "国别")
    private String country;

    @ApiModelProperty(value = "imsi集合查询")
    private List<String> imsiList;
    @ApiModelProperty(value = "imei集合查询")
    private List<String> imeiList;

    private List<Integer> bUserIdList;
}
