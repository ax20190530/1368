package com.hssystem.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class SchemaTableInfoVO {

    @ApiModelProperty(value = "表名")
    private String tableName;
    @ApiModelProperty(value = "描述")
    private String tableComment;
}
