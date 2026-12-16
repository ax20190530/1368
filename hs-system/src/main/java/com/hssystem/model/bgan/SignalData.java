package com.hssystem.model.bgan;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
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
@ApiModel(value="SignalData对象", description="")
@Data
public class SignalData implements Serializable {

    private static final long serialVersionUID=1L;

    @ApiModelProperty(value = "id")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "用户ID")
    private String userId;

    @ApiModelProperty(value = "卫星编号，表示接收数据的来源")
    private Integer satelliteId;

    @ApiModelProperty(value = "接收系统类型“B”：BGAN")
    private String systemType;

    @ApiModelProperty(value = "解调设备编号")
    private Integer modemNo;

    @ApiModelProperty(value = "信令流水号:0x0000~0xFFFF循环")
    private Integer serialnum;

    @ApiModelProperty(value = "开始时间信令起始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss.SSSSSS")
    private LocalDateTime startTime;

    @ApiModelProperty(value = "L下行控守频率 射频频率，取值单位：Hz")
    @JsonProperty("lDownFreq")
    private String lDownFreq;

    @ApiModelProperty(value = "L上行控守频率")
    @JsonProperty("lUpFreq")
    private String lUpFreq;

    @ApiModelProperty(value = "C下行控守频率")
    private Integer cDownFreq;

    @ApiModelProperty(value = "C下行极化方式“L”：左旋极化；“R”：右旋极化")
    private String cpolarity;

    @ApiModelProperty(value = "信令类型编码值 取值参见: 信令类型编码表")
    private Integer signalType;

    @ApiModelProperty(value = "信令名称")
    private String signalName;

    @ApiModelProperty(value = "核心网域识别号“0”：cs-domain“1”：ps-domain“2”：未知 ")
    @TableField("cn_domain_Id")
    private Integer cnDomainId;

    @ApiModelProperty(value = "整型，取值范围：0-255")
    private Integer publicKeyIndex;

    @ApiModelProperty(value = "公钥")
    private String publicKey;

    @ApiModelProperty(value = "用户注册号")
    private String registerRef;

    @ApiModelProperty(value = "信令bcnid")
    private String signalBcnid;

    @ApiModelProperty(value = "信令tbcnid")
    private String signalTbcnid;

    @ApiModelProperty(value = "用户bcnid")
    private String userBcnid;

    @ApiModelProperty(value = "用户tbcnid")
    private String userTbcnid;

    @ApiModelProperty(value = "当前点波束号")
    private Integer spotBeamId;

    @ApiModelProperty(value = "新的信令tbcnid")
    private String newSignalTbcnid;

    @ApiModelProperty(value = "信令方向， 0：前向    1：反向")
    private Integer signalDirection;

    @ApiModelProperty(value = "新的前向频率值")
    private Integer newFwdFreq;

    @ApiModelProperty(value = "载荷类型")
    private Integer bearType;

    @ApiModelProperty(value = "新的前向载荷类型")
    private String newFwdBearType;

    @ApiModelProperty(value = "新的反向载荷类型")
    private String newRetBearType;

    @ApiModelProperty(value = "新的点波束类型")
    private Integer newSpotBeamType;

    @ApiModelProperty(value = "新的点波束类型")
    private Integer newSpotBeamId;

    @ApiModelProperty(value = "呼叫方向“0”：岸->船 to-UE direction“1”：船->岸from-UE direction“2”：方向未知 ")
    private Integer callDirection;

    @ApiModelProperty(value = "BGAN终端类型")
    private Integer ueClass;

    @ApiModelProperty(value = "“0”：正常注册； “1”：紧急情况“2”：未知 ")
    private Integer registerCause;

    @ApiModelProperty(value = "BGAN终端加密标志“1”：密终端； “0”：明终端")
    private Integer cipherFlag;

    @ApiModelProperty(value = "IMSI信息The IMSI shall not exceed 15 digits and the IMEI is composed of 15 digits, the IMEISV is 16 digits 国际移动用户识别号")
    private String imsi;

    @ApiModelProperty(value = "分组临时移动用户识别号")
    @TableField("PTMSI")
    private String ptmsi;

    @ApiModelProperty(value = "TMSI信息")
    @TableField("TMSI")
    private String tmsi;

    @ApiModelProperty(value = "国际移动用户设备号")
    @TableField("IMEI")
    private String imei;

    @ApiModelProperty(value = "国际移动用户设备号")
    @TableField("IMEISV")
    private String imeisv;

    @ApiModelProperty(value = "位置区域识别")
    @TableField("LAI")
    private String lai;

    @ApiModelProperty(value = "路由区域识别")
    @TableField("RAI")
    private String rai;

    @ApiModelProperty(value = "电路域呼叫类型")
    private Integer csCallType;

    @ApiModelProperty(value = "主叫号码")
    private String callerNumber;

    @ApiModelProperty(value = "被叫用户号码")
    private String calledNumber;

    @ApiModelProperty(value = "主叫方子地址")
    private String callerSubAddr;

    @ApiModelProperty(value = "被叫方子地址")
    private String calledSubAddr;

    @ApiModelProperty(value = "PDP地址")
    private String pdpAddress;

    @ApiModelProperty(value = "PDCP头压缩算法类型“0”：rfc-2507；“1”：rfc-3095；“2”：无")
    private Integer pdcpHeaderComp;

    @ApiModelProperty(value = "经度 最长32位，由1位符号位、3位整数位、小数点、若干位小数位构成，位于西经时符号采用“-”，东经时为空。")
    private Double longitude;

    @ApiModelProperty(value = "纬度 最长32位，由1位符号位、3位整数位、小数点、若干位小数位构成，位于南纬时符号采用“-”，北纬时为空。")
    private Double latitude;

    @ApiModelProperty(value = "重要标志“1”：重要； “0”：不重要")
    private Integer importanceLevel;

    @ApiModelProperty(value = "加密和完整性保护算法初始值")
    private String startValue;

    @ApiModelProperty(value = "加密开始帧 描述TM模式下加密开始的帧号")
    private Integer activationTime;

    @ApiModelProperty(value = "完整性保护开始帧号")
    private Integer protInitNum;

    @ApiModelProperty(value = "指示开始使用完整性保护算法 取值范围：0-15")
    private Integer integrityProtAlgo;

    @ApiModelProperty(value = "加密算法")
    private Integer cipheringAlgo;

    @ApiModelProperty(value = "认证参数随机值")
    private String authParaRand;

    @ApiModelProperty(value = "认证算法的参数")
    private String authParaAutn;

    @ApiModelProperty(value = "加密序号")
    private String cipherKeySn;

    @ApiModelProperty(value = "认证响应参数")
    private String authRespPara;

    @ApiModelProperty(value = "加密秘钥序列号 整型，取值范围：0-255")
    private Integer ciphKeySeqNum;

    @ApiModelProperty(value = "接收序列号")
    private Integer receiveNum;

    @ApiModelProperty(value = "是否阅读  0：未读  1：表示已读")
    private Integer readFlag;

    @ApiModelProperty(value = "第一阅读人")
    private Integer readUserId;

    @ApiModelProperty(value = "用户状态")
    private Integer userStatus;

    @ApiModelProperty(value = "第一阅读人")
    private Date createTime;

    @ApiModelProperty(value = "位置类型")
    private Integer uePositionResponseType;

    @ApiModelProperty(value = "位置波束ID")
    private Integer uePositionResponseSpotBeamId;

    @ApiModelProperty(value = "信令原始数据")
    private String originalData;

    @ApiModelProperty(value = "用户名称")
    @TableField(exist = false)
    @JsonProperty("bUserName")
    private String bUserName;

    @ApiModelProperty(value = "描述")
    @TableField(exist = false)
    @JsonProperty("bUserDescription")
    private String bUserDescription;

    @ApiModelProperty(value = "国家")
    @TableField(exist = false)
    @JsonProperty("bUserCountry")
    private String bUserCountry;

    @ApiModelProperty(value = "终端状态名称（前端展示用，不入库）")
    @TableField(exist = false)
    @JsonProperty("statusLabel")
    private String statusLabel;

    @ApiModelProperty(value = "位置文本（前端展示用，不入库）")
    @TableField(exist = false)
    @JsonProperty("position")
    private String position;

    // TODO 测试代码
    public SignalData(){

    }
    public SignalData(String userId,String lDownFreq,String lUpFreq,Integer spotBeamId){
        this.userId = userId;
        this.lDownFreq = lDownFreq;
        this.lUpFreq = lUpFreq;
        this.spotBeamId = spotBeamId;

    }

}
