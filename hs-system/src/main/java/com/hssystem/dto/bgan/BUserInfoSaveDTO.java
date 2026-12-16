package com.hssystem.dto.bgan;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class BUserInfoSaveDTO {

    @ApiModelProperty(value = "目标用户id")
    private Long id;
    @ApiModelProperty(value = "用户名称")
    private String name;
    @ApiModelProperty(value = "国别")
    private String country;
    @ApiModelProperty(value = "备注")
    private String description;
    @ApiModelProperty(value = "创建用户ID")
    private String createUserId;
    @ApiModelProperty(value = "创建用户")
    private String createUserName;
    @ApiModelProperty(value = "严控类型")
    private Integer importantLevel;

    @ApiModelProperty(value = "关联IMSI号集合")
    private List<String> imsiList;
    @ApiModelProperty(value = "关联设备号集合")
    private List<String> imeiList;

}
