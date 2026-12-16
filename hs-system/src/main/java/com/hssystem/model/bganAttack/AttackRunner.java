package com.hssystem.model.bganAttack;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 攻击模式运行记录信息， 包括攻击启停时间， 以及攻击时设备所在位置信息， 配置信息等等
 * </p>
 *
 * @author xxxx
 * @since 2024-07-04
 */
@ApiModel(value="AttackRunner对象", description="攻击模式运行记录信息， 包括攻击启停时间， 以及攻击时设备所在位置信息， 配置信息等等")
@Data
public class AttackRunner implements Serializable {

    private static final long serialVersionUID=1L;

    @ApiModelProperty(value = "ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "攻击运行ID")
    private String runnerId;

    @ApiModelProperty(value = "卫星ID")
    private Integer satelliteId;

    @ApiModelProperty(value = "起始时间")
    private Date startTime;

    @ApiModelProperty(value = "结束时间")
    private Date endTime;

    @ApiModelProperty(value = "收发设备工作模式  1： I型 灵巧式  2：软卫星 3： 软终端")
    private Integer workingMode;

    @ApiModelProperty(value = "设备经度")
    private Double longitude;

    @ApiModelProperty(value = "设备纬度")
    private Double latitude;

    @ApiModelProperty(value = "配置")
    private String config;

    @ApiModelProperty(value = "运行状态")
    private Integer status;

    @ApiModelProperty(value = "创建时间")
    private Date createTime;

    @ApiModelProperty(value = "更新时间")
    private Date updateTime;

    public AttackRunner(){

    }

    public AttackRunner(String runnerId,Date startTime,Integer workingMode,Integer status){
        this.runnerId = runnerId;
        this.startTime = startTime;
        this.workingMode = workingMode;
        this.status = status;
    }
}
