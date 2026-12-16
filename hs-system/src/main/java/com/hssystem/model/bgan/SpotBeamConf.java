package com.hssystem.model.bgan;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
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
 * @since 2024-03-02
 */
@ApiModel(value="SpotBeamConf对象", description="")
@Data
public class SpotBeamConf implements Serializable {

    private static final long serialVersionUID=1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Integer satelliteId;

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

    @ApiModelProperty(value = "窄点波束ID列表")
    private String narrowSpotBeamId;

    @ApiModelProperty(value = "宽点波束ID列表")
    private String regionalSpotBeamId;

    @ApiModelProperty(value = "更新时间")
    private Date updateTime;

    @ApiModelProperty(value = "创建时间")
    private Date createTime;

}
