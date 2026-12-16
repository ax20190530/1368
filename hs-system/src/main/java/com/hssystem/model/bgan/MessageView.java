package com.hssystem.model.bgan;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * VIEW
 * </p>
 *
 * @author xxxx
 * @since 2024-03-13
 */
@ApiModel(value="MessageView对象", description="")
@Data
public class MessageView implements Serializable {

    private static final long serialVersionUID=1L;

    private Long id;

    private String fileNo;

    private String systemType;

    private Integer satelliteId;

    private String modeNo;

    @JsonProperty("lDownFreq")
    private String lDownFreq;

    @JsonProperty("lUpFreq")
    private String lUpFreq;

    private Integer cDownFreq;

    private Integer cPolarity;

    private String registerRef;

    private String signalBcnid;

    private String signalTbcnid;

    private String userBcnid;

    private String userTbcnid;

    private Integer spotBeamId;

    private Integer serviceType;

    private Integer serviceCode;

    private Integer callDirection;

    private Integer ueClassId;

    private Integer cipheringFlag;

    private String imsi;

    private String tmsi;

    private String imei;

    private String imeisv;

    private String ptmsi;

    private String callerNumber;

    private String calledNumber;

    private String pdpAddress;

    private Integer pdcpHeaderComp;

    private Double longitude;

    private Double latitude;

    private Integer importanceLevel;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss.SSSSSS")
    private String startTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss.SSSSSS")
    private String endTime;

    private Integer fileType;

    private String callEndWay;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    private Integer voiceDuration;

    private String processFilePath;

}
