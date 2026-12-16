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
 * @since 2024-01-19
 */
@ApiModel(value="Satellite对象", description="")
@Data
public class Satellite implements Serializable {

    private static final long serialVersionUID=1L;

    @ApiModelProperty(value = "id")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "卫星ID号")
    private Integer satelliteId;

    @ApiModelProperty(value = "接收到这条记录卫星信息的源卫星ID")
    private Integer srcSatelliteId;

    @ApiModelProperty(value = "文件名称")
    private String fileNo;

    @ApiModelProperty(value = "接收频率")
    private Integer receiveFreq;

    @ApiModelProperty(value = "位置定义")
    private String location;

    @ApiModelProperty(value = "最后更新时间")
    private Date lastTime;

    @ApiModelProperty(value = "创建时间")
    private Date createTime;

    @ApiModelProperty(value = "系统类型 B:BGAN")
    private String systemType;

    @ApiModelProperty(value = "全球波束（主）")
    private Integer primaryFreq;

    @ApiModelProperty(value = "全球波束（备用）")
    private Integer alternateFreq;

    @ApiModelProperty(value = "保留字段")
    private String reserver;

}
