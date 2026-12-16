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
@ApiModel(value="RegionalRegisterFreq对象", description="")
@Data
public class RegionalRegisterFreq implements Serializable {

    private static final long serialVersionUID=1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "文件名")
    private String fileNo;

    @ApiModelProperty(value = "创建时间")
    private Date createTime;

    @ApiModelProperty(value = "最后更新时间")
    private Date lastTime;

    @ApiModelProperty(value = "卫星编号")
    private Integer satelliteId;

    @ApiModelProperty(value = "系统类型")
    private String systemType;

    @ApiModelProperty(value = "接收频率")
    private Integer receiveFreq;

    @ApiModelProperty(value = "点波束编号")
    private Integer spotBeamId;

    @ApiModelProperty(value = "反向注册频率")
    private Integer returnRegisterFreq;

    @ApiModelProperty(value = "反向频率载荷类型")
    private Integer returnBearType;

    private String reserver;

}
