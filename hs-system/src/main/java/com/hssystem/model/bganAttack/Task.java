package com.hssystem.model.bganAttack;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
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
 * @since 2024-03-25
 */
@ApiModel(value="Task对象", description="")
@Data
public class Task implements Serializable {

    private static final long serialVersionUID=1L;

    @ApiModelProperty(value = "ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "runnerId")
    private String runnerId;

    @ApiModelProperty(value = "任务ID")
    private String taskId;

    @ApiModelProperty(value = "任务名称")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String name;

    @ApiModelProperty(value = "任务创建账户")
    private String account;

    @ApiModelProperty(value = "任务创建人")
    private String owner;

    @ApiModelProperty(value = "任务创建时间")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    @ApiModelProperty(value = "任务实际执行时间")
    private Date execTime;

    @ApiModelProperty(value = "任务实际结束时间")
    private Date finishTime;

    @ApiModelProperty(value = "任务计划开始时间(上位机下发）")
    private Date startTime;

    @ApiModelProperty(value = "任务计划结束时间(上位机下发）")
    private Date endTime;

    @ApiModelProperty(value = "任务状态")
    private Integer status;

    @ApiModelProperty(value = "评估结果 0：失败 1：成功")
    private Integer result;

    @ApiModelProperty(value = "是否已删除 0：未删除  1： 已删除")
    private Integer deleteFlag;

    @ApiModelProperty(value = "任务执行模式 1： 自动执行， 0： 手动执行")
    private Integer execMode;

    @ApiModelProperty(value = "收发设备工作模式  1： I型 灵巧式  2：软卫星 3： 软终端")
    private Integer workingMode;

    @ApiModelProperty(value = "训练模式：0-否，1-是")
    private Integer trainingMode;
    @ApiModelProperty(value = "训练模式ID")
    private String trainingModeId;

    @ApiModelProperty(value = "任务类型 1:  前向链路信号 2:  反向链路信号 3:  灵巧式干扰 4：软卫星系统初始化 5：注册 6：短信 7：电话 8：上网 9： 位置更新")
    private Integer taskTypeId;

    @ApiModelProperty(value = "延时")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private Integer sid;

    @ApiModelProperty(value = "发射功率 dBm")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private Integer txPower;

    @ApiModelProperty(value = "IMSI")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String imsi;

    @ApiModelProperty(value = "kiAes")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String kiAes;

    @ApiModelProperty(value = "opcAes")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String opcAes;

    @ApiModelProperty(value = "终端类型")
    private Integer ueClass;

    @ApiModelProperty(value = "版本")
    private Integer iaiVersion;

    @ApiModelProperty(value = "模拟经度")
    @JsonProperty("mLongitude")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private Double mLongitude;

    @ApiModelProperty(value = "模拟纬度")
    @JsonProperty("mLatitude")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private Double mLatitude;

    @ApiModelProperty(value = "设备经度")
    @JsonProperty("sLongitude")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private Double sLongitude;

    @ApiModelProperty(value = "设备纬度")
    @JsonProperty("sLatitude")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private Double sLatitude;

    @ApiModelProperty(value = "实际海拔")
    @JsonProperty("sAltitude")
    private Double sAltitude;

    @ApiModelProperty(value = "IMEI")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String imei;

    @ApiModelProperty(value = "tbcnid")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String tbcnid;

    @ApiModelProperty(value = "L上行频率 射频频率，取值单位：Hz")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    @JsonProperty("lUpFreq")
    private Integer lUpFreq;

    @ApiModelProperty(value = "L下行频率 射频频率，取值单位：Hz")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    @JsonProperty("lDownFreq")
    private Integer lDownFreq;

    @ApiModelProperty(value = "载荷类型 0 R20T05Q 1 R20T1Q, 2 R20T1X, 3 R20T2Q, 4 R20T2X, 5 R20T45Q, 6 R20T45X, 7 R5T1X, 8 R5T2Q, 9 R5T2X, 10 R5T45Q, 11 R5T45X, 12 F80T025Q, 13 F80T1Q, 14 F80T1X, 15 F80T45X, 16 F80T1Q1B, 17 R80T05Q, 18 R80T1Q HDR + 32 32 FR80T25X4, 33 FR80T25X16, 34 FR80T25X32, 35 FR80T25X64, 36 FR80T5X4, 37 FR80T5X16, 38 FR80T5X32, 39 FR80T5X64 SBB + 64 64  R20T05Q, 65  R20T1Q, 66 R20T1X, 67 R20T2Q, 68 R20T2X, 69 R20T45Q, 70 R20T45X, 71 R5T1X, 72 R5T2Q, 73 R5T2X, 74 R5T45Q, 75 R5T45X, 76 F80T025Q, 77 F80T1Q, 78 F80T1X, 79 F80T45X, 80 F80T1Q1B, 81 R80T05Q, 82 R80T1Q ")
    private Integer bearType;

    @ApiModelProperty(value = "uw类型 L8-H8")
    private String uwType;

    @ApiModelProperty(value = "uw编码类型  FBB/ SBB")
    private String uwEncodeType;

    @ApiModelProperty(value = "持续时长")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private Integer duration;

    @ApiModelProperty(value = "时隙号")
    private Integer slotNumber;

    @ApiModelProperty(value = "主叫号")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String callerNumber;

    @ApiModelProperty(value = "被叫号")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String calledNumber;

    @ApiModelProperty(value = "短信内容")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String smsContent;

    @ApiModelProperty(value = "短信中心号")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String smsCenter;

    @ApiModelProperty(value = "网络业务")
    private String ip;

    @ApiModelProperty(value = "卫星ID")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private Integer satelliteId;

    @ApiModelProperty(value = "波束号")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private Integer spotBeamId;

    @ApiModelProperty(value = "16进制数据")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String hexadecimal;

    @ApiModelProperty(value = "更新时间")
    private Date updateTime;

    @ApiModelProperty(value = "上位机下发任务")
    private Integer weaponTaskId;

    @ApiModelProperty(value = "呼叫方向")
    private Integer callDirection;

    @ApiModelProperty(value = "话音数据编码")
    private Integer voiceIndex;

    @ApiModelProperty(value = "根据半径和自身位置自动计算波束、频率和发射功率(单位：km)")
    private Integer radius;

    @ApiModelProperty(value = "是否加密终端")
    private Integer cipher;

    @ApiModelProperty(value = "pdcp")
    private Integer pdcp;

    @ApiModelProperty(value = "扩展能力")
    private Integer extension;

    @ApiModelProperty(value = "apn")
    private Integer apn;

    @ApiModelProperty(value = "APN用户名")
    private Integer apnUser;

    @ApiModelProperty(value = "APN密码")
    private Integer apnPassword;

    @ApiModelProperty(value = "间隔时间 单位：秒，表示每个频点发射的时间填0代表由WQ自行判断")
    private Integer intervalTime;

}
