package com.hssystem.vo.bgan;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 
 * </p>
 *
 * @author xxxx
 * @since 2024-01-19
 */
@ApiModel(value="SatelliteVO对象", description="")
@Data
public class SatelliteVO implements Serializable {

    @ApiModelProperty(value = "卫星ID号")
    private Integer satelliteId;

    @ApiModelProperty(value = "卫星名称")
    private String satelliteName;

    @ApiModelProperty(value = "接收到这条记录卫星信息的源卫星ID")
    private Integer srcSatelliteId;

    @ApiModelProperty(value = "接收到这条记录卫星信息的源卫星名称")
    private String srcSatelliteName;

    @ApiModelProperty(value = "接收频率")
    private Integer receiveFreq;

    private Integer globalFreq;

    @ApiModelProperty(value = "方位角")
    private Double bearing;

    @ApiModelProperty(value = "俯仰角")
    private Double elevation;

    @ApiModelProperty(value = "位置定义")
    private String location;

    private Double longitude;

    @ApiModelProperty(value = "最后更新时间")
    private Date lastTime;

    @ApiModelProperty(value = "系统类型 B:BGAN")
    private String systemType;

    @ApiModelProperty(value = "全球波束（主）")
    private Integer primaryFreq;

    @ApiModelProperty(value = "全球波束（备用）")
    private Integer alternateFreq;

    @ApiModelProperty(value = "保留字段")
    private String reserver;

}
