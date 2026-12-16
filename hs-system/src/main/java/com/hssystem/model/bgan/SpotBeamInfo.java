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
 * @since 2024-05-15
 */
@ApiModel(value="SpotBeamInfo对象", description="")
@Data
public class SpotBeamInfo implements Serializable {

    private static final long serialVersionUID=1L;

    @ApiModelProperty(value = "id")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "点波束id")
    private Integer spotBeamId;

    @ApiModelProperty(value = "卫星id")
    private Integer satelliteId;

    @ApiModelProperty(value = "B / G")
    private String systemType;

    @ApiModelProperty(value = "点波束类型:(1-区域，2-窄点)")
    private Integer beamType;

    @ApiModelProperty(value = "点波束覆盖图版本号")
    private String spotBeamMapVersion;

    @ApiModelProperty(value = "点波束的位置信息")
    private String position;

    @ApiModelProperty(value = "前向频率列表")
    private String fwdFreq;

    @ApiModelProperty(value = "反向频率列表")
    private String retFreq;

    @ApiModelProperty(value = "最后更新时间")
    private Date updateTime;

}
