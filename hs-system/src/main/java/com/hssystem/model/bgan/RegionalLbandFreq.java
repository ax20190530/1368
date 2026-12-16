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
@ApiModel(value="RegionalLbandFreq对象", description="")
@Data
public class RegionalLbandFreq implements Serializable {

    private static final long serialVersionUID=1L;

    @TableId(value = "id", type = IdType.AUTO)
    @ApiModelProperty(value = "id")
    private Long id;

    @ApiModelProperty(value = "文件名")
    private String fileNo;

    private Date createTime;

    private Date lastTime;

    @ApiModelProperty(value = "卫星编号")
    private Integer satelliteId;

    @ApiModelProperty(value = "接收频率")
    private Integer receiveFreq;

    private String systemType;

    @ApiModelProperty(value = "区域波束号")
    private Integer spotBeamId;

    @ApiModelProperty(value = "区域前向波速频率")
    private Integer forwardFreq;

    @ApiModelProperty(value = "区域前向波束频率载荷类型")
    private Integer bearType;

    private String reserver;

}
