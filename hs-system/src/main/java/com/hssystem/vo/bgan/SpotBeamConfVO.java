package com.hssystem.vo.bgan;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * <p>
 * 
 * </p>
 *
 * @author xxxx
 * @since 2024-03-02
 */
@ApiModel(value="SpotBeamConfVO对象", description="")
@Data
public class SpotBeamConfVO implements Serializable {

    private Long id;

    private Integer satelliteId;

    private String satelliteName;

    private Integer globalFreq;

    private Double sateLocation;

    private String systemType;

    @ApiModelProperty(value = "海拔")
    private Double altitude;

    @ApiModelProperty(value = "经度")
    private Double longitude;

    @ApiModelProperty(value = "纬度")
    private Double latitude;

    @ApiModelProperty(value = "来源(0:手动 1:GPS 2:北斗)")
    private Integer sourceType;

    private String sourceTypeLabel;

    @ApiModelProperty(value = "窄点波束ID列表")
    private List<Integer> narrowSpotBeamId;

    @ApiModelProperty(value = "宽点波束ID列表")
    private List<Integer> regionalSpotBeamId;

}
