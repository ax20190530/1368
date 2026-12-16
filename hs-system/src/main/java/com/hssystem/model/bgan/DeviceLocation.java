package com.hssystem.model.bgan;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

import static com.hssystem.common.constant.CommonConstants.GPS_SOURCE_TYPE;

/**
 * <p>
 *
 * </p>
 *
 * @author xxxx
 * @since 2024-01-26
 */
@ApiModel(value="DeviceLocation对象", description="")
@Data
public class DeviceLocation implements Serializable {

    private static final long serialVersionUID=1L;

    @ApiModelProperty(value = "ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "海拔")
    private Double altitude;

    @ApiModelProperty(value = "经度")
    private Double longitude;

    @ApiModelProperty(value = "纬度")
    private Double latitude;

    @ApiModelProperty(value = "来源(1:GPS 2:北斗)")
    private Integer sourceType;

    @ApiModelProperty(value = "卫星时间")
    private Date satelliteTime;

    @ApiModelProperty(value = "创建时间")
    private Date createTime;

    public DeviceLocation(){

    }

    /**
     *
     * @param altitude
     * @param longitude
     * @param latitude
     * @param satelliteTime
     */
    public DeviceLocation(Double altitude,Double longitude,Double latitude,Date satelliteTime){
        this.altitude = altitude;
        this.longitude = longitude;
        this.latitude = latitude;
        this.sourceType = GPS_SOURCE_TYPE;
        this.satelliteTime = satelliteTime;
    }
}
