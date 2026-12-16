package com.hssystem.dto.bgan;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class TargetPositionQueryDTO {
    @ApiModelProperty(value = "关联IMSI号集合")
    private List<String> imsiList;
    @ApiModelProperty(value = "关联设备号集合")
    private List<String> imeiList;
}
