package com.hssystem.model.bgan;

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
 * @since 2024-01-29
 */
@ApiModel(value="Speech对象", description="")
@Data
public class Speech implements Serializable {

    private static final long serialVersionUID=1L;

    @ApiModelProperty(value = "索引id")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "文件名")
    private String fileNo;

    @ApiModelProperty(value = "卫星位置编码，表示接收数据的来源")
    private Integer satelliteId;

    @ApiModelProperty(value = "接收系统类型 B :BGAN")
    private String systemType;

    @ApiModelProperty(value = "解调设备编号")
    private String modeNo;

    @ApiModelProperty(value = "L下行控守频率 射频频率，取值单位：Hz")
    @JsonProperty("lDownFreq")
    private String lDownFreq;

    @ApiModelProperty(value = "L上行控守频率 射频频率，取值单位：Hz")
    @JsonProperty("lUpFreq")
    private String lUpFreq;

    @ApiModelProperty(value = "C下行控守频率 射频频率，取值单位：Hz")
    private Integer cDownFreq;

    @ApiModelProperty(value = "C下行极化方式")
    private Integer cPolarity;

    @ApiModelProperty(value = "注册参考号")
    private String registerRef;

    @ApiModelProperty(value = "信令bcnid")
    private String signalBcnid;

    @ApiModelProperty(value = "信令tbcnid")
    private String signalTbcnid;

    @ApiModelProperty(value = "用户bcnid")
    private String userBcnid;

    @ApiModelProperty(value = "用户tbcnid")
    private String userTbcnid;

    @ApiModelProperty(value = "点波束id")
    private Integer spotBeamId;

    @ApiModelProperty(value = "业务数据报文的业务类型 业务类型：“1”：电路域业务（CS）“2”：分组域业务（PS）“3”：短消息 ")
    private Integer serviceType;

    @ApiModelProperty(value = "业务数据报文的信息码型")
    private Integer serviceCode;

    @ApiModelProperty(value = "呼叫方向“0”：岸->船 to-UE direction“1”：船->岸from-UE direction“2”：方向未知 ")
    private Integer callDirection;

    @ApiModelProperty(value = "BGAN终端类型")
    private Integer ueClassId;

    @ApiModelProperty(value = "BGAN终端加密标志“1”：密终端； “0”：明终端")
    private Integer cipheringFlag;

    @ApiModelProperty(value = "IMSI信息 The IMSI shall not exceed 15 digits and the IMEI is composed of 15 digits, the IMEISV is 16 digits")
    private String imsi;

    @ApiModelProperty(value = "分组TMSI信息")
    private String ptmsi;

    @ApiModelProperty(value = "TMSI信息")
    private String tmsi;

    @ApiModelProperty(value = "IMEI信息")
    private String imei;

    @ApiModelProperty(value = "IMEISV信息")
    private String imeisv;

    @ApiModelProperty(value = "主叫用户号码")
    private String callerNumber;

    @ApiModelProperty(value = "被叫用户号码")
    private String calledNumber;

    @ApiModelProperty(value = "重要标志“1”：重要； “0”：不重要")
    private Integer importanceLevel;

    @ApiModelProperty(value = "建链时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss.SSSSSS")
    private LocalDateTime startTime;

    @ApiModelProperty(value = "ip地址")
    private String pdpAddress;

    @ApiModelProperty(value = "PDCP头压缩算法类型“0”：rfc-2507；“1”：rfc-3095；“2”：未知 ")
    private Integer pdcpHeaderComp;

    @ApiModelProperty(value = "经度 最长32位，由1位符号位、3位整数位、小数点、若干位小数位构成，位于西经时符号采用“-”，东经时为空。")
    private Double longitude;

    @ApiModelProperty(value = "纬度 最长32位，由1位符号位、3位整数位、小数点、若干位小数位构成，位于南纬时符号采用“-”，北纬时为空。")
    private Double latitude;

    @ApiModelProperty(value = "前向报文文件存储路径")
    private String fwdFilePath;

    @ApiModelProperty(value = "反向报文文件存储路径")
    private String retFilePath;

    @ApiModelProperty(value = "拆链时间 报文组报结束时间: 年-月-日 时:分:秒“2023-07-24 16:35:43” ")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss.SSSSSS")
    private LocalDateTime endTime;

    @ApiModelProperty(value = "")
    private Integer fileType;

    @ApiModelProperty(value = "拆链方式“X”：信令正常拆链“T”：当相同属性参数的用户再次发生建链时，此次组报拆链“C”：超时拆链 ")
    private String callEndWay;

    @ApiModelProperty(value = "是否阅读 0：未读 1：已读")
    private Integer readFlag;

    @ApiModelProperty(value = "阅报用户id")
    private Integer readUserId;

    @ApiModelProperty(value = "阅报时间")
    private Date readTime;

    @ApiModelProperty(value = "还原处理状态")
    private Integer processFlag;

    @ApiModelProperty(value = "还原处理时间")
    private Date processTime;

    @ApiModelProperty(value = "还原文件名称")
    private String processFileName;

    @ApiModelProperty(value = "还原文件路径")
    private String processFilePath;

    @ApiModelProperty(value = "还原数据大小")
    private Integer processContentSize;

    @ApiModelProperty(value = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    @ApiModelProperty(value = "语音时长")
    private Integer voiceDuration;

}
