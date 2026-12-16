package com.hssystem.model.bganAttack;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * <p>
 * VIEW
 * </p>
 *
 * @author xxxx
 * @since 2024-11-01
 */
@ApiModel(value="SignalDataAll对象", description="VIEW")
@Data
public class SignalDataAll implements Serializable {

    private static final long serialVersionUID=1L;
    private Long id;

    @ApiModelProperty(value = "任务ID")
    private String taskId;
    @ApiModelProperty(value = "用户ID")
    private String userId;
    @ApiModelProperty(value = "取值参见: 信令类型编码表")
    private Integer signalType;

    @ApiModelProperty(value = "信令名称")
    private String signalName;

    private String bcnid;

    @ApiModelProperty(value = "信令tbcnid")
    private String signalTbcnid;

    @ApiModelProperty(value = "用户tbcnid")
    private String userTbcnid;

    private String imsi;

    private String imei;

    private String imeisv;

    private String ptmsi;

    private String tmsi;

    @ApiModelProperty(value = "前反向  0： fwd 1: ret")
    private Integer signalDirection;

    @ApiModelProperty(value = "波束类型 0: 全球  1： 区域  2： 窄点")
    private Integer spotBeamType;

    @ApiModelProperty(value = "波束ID 0~255")
    private Integer spotBeamId;

    @ApiModelProperty(value = "前向频点")
    @JsonProperty("lDownFreq")
    private String lDownFreq;
    @ApiModelProperty(value = "反向频点")
    @JsonProperty("lUpFreq")
    private String lUpFreq;

    @ApiModelProperty(value = "被叫用户号码")
    private String calledNumber;
    @ApiModelProperty(value = "主叫号码")
    private String callerNumber;

    @ApiModelProperty(value = "载荷类型")
    private Integer bearType;

    @ApiModelProperty(value = "UW 类型 0:非分散UW FBB LBB 1: Distributed Unique Word  SBB")
    private Integer uwType;

    @ApiModelProperty(value = "L8-H8")
    private Integer uwEncodeType;

    @ApiModelProperty(value = "发送时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss.SSSSSS")
    private LocalDateTime startTime;

    private Integer dataLen;

    private String data;

    @ApiModelProperty(value = "创建时间")
    private Date createTime;
    @ApiModelProperty(value = "PDP地址")
    private String pdpAddress;
    @ApiModelProperty(value = "卫星ID")
    private Integer satelliteId;


}
