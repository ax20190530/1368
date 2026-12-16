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
 * @since 2024-01-22
 */
@ApiModel(value="SpotBeamMap对象", description="")
@Data
public class SpotBeamMap implements Serializable {

    private static final long serialVersionUID=1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "父级点波束编号")
    private Integer recSpotBeamId;

    @ApiModelProperty(value = "文件名")
    private String fileNo;

    @ApiModelProperty(value = "创建时间")
    private Date createTime;

    private Date lastTime;

    @ApiModelProperty(value = "卫星编号")
    private Integer satelliteId;

    private String systemType;

    @ApiModelProperty(value = "接收频率")
    private Integer receiveReq;

    @ApiModelProperty(value = "点波束类型")
    private Integer beamType;

    @ApiModelProperty(value = "点波束覆盖图版本号")
    private Integer spotBeamMapVersion;

    @ApiModelProperty(value = "点波束数量")
    private Integer spotBeamNum;

    @ApiModelProperty(value = "多边形顶点数")
    private Integer pointsNum;

    @ApiModelProperty(value = "点波束编号")
    private Integer spotBeamId;

    @ApiModelProperty(value = "经度")
    private Integer lat;

    @ApiModelProperty(value = "纬度")
    private Integer lon;

    @ApiModelProperty(value = "顶点编号")
    private Integer pointNo;

}
