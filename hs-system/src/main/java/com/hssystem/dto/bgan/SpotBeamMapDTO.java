package com.hssystem.dto.bgan;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
import java.util.List;

@ApiModel(value="SpotBeamMapDTO对象", description="")
@Data
public class SpotBeamMapDTO {

    @ApiModelProperty(value = "卫星编号")
    Integer satelliteId;

    @ApiModelProperty(value = "点波束类型")
    Integer beamType;

    @ApiModelProperty(value = "点波束编号")
    Integer spotBeamId;

    @ApiModelProperty(value = "宽点波束编号列表")
    List<Integer> spotBeamIdList;

    @ApiModelProperty(value = "最后更新时间")
    private Date lastTime;

}
