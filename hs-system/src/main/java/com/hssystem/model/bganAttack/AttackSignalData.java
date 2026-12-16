package com.hssystem.model.bganAttack;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Date;

/**
 * <p>
 * 
 * </p>
 *
 * @author xxxx
 * @since 2024-03-25
 */
@ApiModel(value="AttackSignalData对象", description="")
@Data
public class AttackSignalData implements Serializable {

    private static final long serialVersionUID=1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "用户ID")
    private String userId;

    @ApiModelProperty(value = "runnerId")
    private String runnerId;

    @ApiModelProperty(value = "runnerType")
    private Integer runnerType;

    @ApiModelProperty(value = "任务ID")
    private String taskId;

    @ApiModelProperty(value = "取值参见: 信令类型编码表")
    private Integer signalType;

    @ApiModelProperty(value = "严控等级")
    private Integer importanceLevel;

    @ApiModelProperty(value = "信令名称")
    private String signalName;

    private Integer bcnid;

    private String signalTbcnid;

    private String userTbcnid;

    private String imsi;

    private String imei;

    private String imeisv;

    private String ptmsi;

    private String tmsi;

    @ApiModelProperty(value = "前反向  0： fwd 1: ret")
    private Integer signalDirection;

    @ApiModelProperty(value = "收发类型  0： rx  1： tx")
    private Integer operator;

    @ApiModelProperty(value = "波束类型 0: 全球  1： 区域  2： 窄点")
    private Integer spotBeamType;

    @ApiModelProperty(value = "波束ID 0~255")
    private Integer spotBeamId;

    @ApiModelProperty(value = "频点")
    private Integer freq;

    @ApiModelProperty(value = "L下行控守频率 射频频率，取值单位：Hz")
    @JsonProperty("lDownFreq")
    private Integer lDownFreq;

    @ApiModelProperty(value = "L上行控守频率 射频频率，取值单位：Hz")
    @JsonProperty("lUpFreq")
    private Integer lUpFreq;

    @ApiModelProperty(value = "通道号")
    private Integer channelNo;

    @ApiModelProperty(value = "载荷类型")
    private Integer bearType;

    @ApiModelProperty(value = "UW 类型 0:非分散UW FBB LBB 1: Distributed Unique Word  SBB")
    private Integer uwType;

    @ApiModelProperty(value = "L8-H8")
    private Integer uwEncodeType;

    @ApiModelProperty(value = "延时")
    private Integer sid;

    @ApiModelProperty(value = "时隙号")
    private Integer slotNumber;

    @ApiModelProperty(value = "dB")
    private Integer gain;

    @ApiModelProperty(value = "发送时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss.SSSSSS")
    private LocalDateTime startTime;

    @ApiModelProperty(value = "发送序列号")
    private Integer ns;

    @ApiModelProperty(value = "接收序列号")
    private Integer nr;

    private Integer dataLen;

    private String data;

    @ApiModelProperty(value = "创建时间")
    private Date createTime;
}
