package com.hssystem.dto.bgan;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@ApiModel(value="SatelliteDTO对象", description="")
@Data
public class SpotBeamInfoDTO {

    @ApiModelProperty(value = "卫星号")
    private Integer satelliteId;

    @ApiModelProperty(value = "接收系统类型")
    private String systemType;

    @ApiModelProperty(value = "点波束类型")
    private Integer beamType;

    @ApiModelProperty(value = "接收系统类型")
    private Integer spotBeamMapVersion;

    @ApiModelProperty(value = "波束号")
    private Integer spotBeamId;

    @ApiModelProperty(value = "生成数据数量（波束号0开始生成）")
    private Integer generateNum;

    @ApiModelProperty(value = "查询几日之内的数据")
    private Integer day;

    public SpotBeamInfoDTO() {
    }

    public SpotBeamInfoDTO(Integer satelliteId, String systemType, Integer spotBeamId) {
        this.satelliteId = satelliteId;
        this.systemType = systemType;
        this.spotBeamId = spotBeamId;
    }
}
