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
 * @since 2024-01-29
 */
@ApiModel(value="TargetPosition对象", description="")
@Data
public class TargetPosition implements Serializable {

    private static final long serialVersionUID=1L;

    @ApiModelProperty(value = "索引id")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "用户ID")
    private String userId;

    @ApiModelProperty(value = "文件名")
    private String fileNo;

    @ApiModelProperty(value = "卫星位置编码，表示接收数据的来源")
    private Integer satelliteId;

    @ApiModelProperty(value = "接收系统类型B:BGAN")
    private String systemType;

    @ApiModelProperty(value = "解调设备编号")
    private String modeNo;

    @ApiModelProperty(value = "L上行控守频率 射频频率，取值单位：Hz")
    private Integer lUpFreq;

    @ApiModelProperty(value = "C下行控守频率 射频频率，取值单位：Hz")
    private Integer cDownFreq;

    @ApiModelProperty(value = "C下行极化方式")
    private Integer cPolarity;

    @ApiModelProperty(value = "注册参考号")
    private String registerRef;

    @ApiModelProperty(value = "信令bcnid")
    private String signalBcnid;

    @ApiModelProperty(value = "信令tbcnid")
    private String signalTempBcnid;

    @ApiModelProperty(value = "点波束id")
    private Integer spotBeamId;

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

    @ApiModelProperty(value = "重要标志“1”：重要； “0”：不重要")
    private Integer importanceLevel;

    @ApiModelProperty(value = "公钥索引")
    private String publichKeyIndex;

    @ApiModelProperty(value = "终端位置信息数据长度")
    private Integer gpsDataLen;

    @ApiModelProperty(value = "终端位置信息数据内容")
    private String gpsData;

    @ApiModelProperty(value = "GPS位置时间")
    private Date gpsTime;

    @ApiModelProperty(value = "建链时间")
    private Date startTime;

    @ApiModelProperty(value = "最长32位，由1位符号位、3位整数位、小数点、若干位小数位构成，位于西经时符号采用“-”，东经时为空。")
    private Double longitude;

    @ApiModelProperty(value = "最长32位，由1位符号位、3位整数位、小数点、若干位小数位构成，位于南纬时符号采用“-”，北纬时为空。")
    private Double latitude;

    @ApiModelProperty(value = "报文文件存储路径")
    private String filePath;

    @ApiModelProperty(value = "创建时间")
    private Date createTime;

    @ApiModelProperty(value = "位置类型")
    private Integer uePositionResponseType;

    @ApiModelProperty(value = "位置波束ID")
    private Integer uePositionResponseSpotBeamId;

}
