package com.hssystem.model.bganAttack;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 抵近任务时帧收到的用户信息
 * </p>
 *
 * @author xxxx
 * @since 2024-07-23
 */
@ApiModel(value="ApproachUe对象", description="抵近任务时帧收到的用户信息")
@Data
public class ApproachUe implements Serializable {

    private static final long serialVersionUID=1L;

    private Long id;

    @ApiModelProperty(value = "终端类型")
    private String ueClass;

    @ApiModelProperty(value = "imsi 号码")
    private String imsi;

    @ApiModelProperty(value = "电话号码")
    private String callNumber;

    @ApiModelProperty(value = "经度")
    private Double longitude;

    @ApiModelProperty(value = "纬度")
    private Double latitude;

    @ApiModelProperty(value = "重要标志 -1: 忽略   0：未知 1：一般  2：重要")
    private Integer importantLevel;

    @ApiModelProperty(value = "起始时间")
    private Date startTime;

    @ApiModelProperty(value = "结束时间")
    private Date endTime;

    @ApiModelProperty(value = "通讯状态  1： 注册  2： 电话  3：上网  4：短信")
    private Integer status;

    @ApiModelProperty(value = "攻击模式运行的id")
    private String runnerId;

    @ApiModelProperty(value = "波束id")
    private Integer spotBeamId;

    @ApiModelProperty(value = "创建时间")
    private Date createTime;

}
