package com.hssystem.dto.bganAttack;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hssystem.common.base.PageParam;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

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
public class SignalDataAllQueryDTO extends PageParam implements Serializable {

    @ApiModelProperty(value = "任务ID")
    private String taskId;

    private String userId;

    private Integer signalType;

    private String signalName;

    private String bcnid;

    private List<String> tbcnidList;

    private String imsi;

    private String imei;

    private String imeisv;

    private List<String> ptmsiList;

    private String tmsi;

    @ApiModelProperty(value = "信令方向")
    private List<Integer> signalDirection;

    private Integer spotBeamType;


    @ApiModelProperty(value = "前向频点")
    private String lDownFreq;
    @ApiModelProperty(value = "反向频点")
    private String lUpFreq;

    @ApiModelProperty(value = "被叫用户号码")
    private String calledNumber;
    @ApiModelProperty(value = "主叫号码")
    private String callerNumber;

    private Integer bearType;

    private Integer uwType;

    private Integer uwEncodeType;

    private Integer dataLen;

    private String data;

    @ApiModelProperty(value = "开始时间")
    private String startTime;
    @ApiModelProperty(value = "结束时间")
    private String endTime;
    @ApiModelProperty(value = "Ip地址")
    private String pdpAddress;

    @ApiModelProperty(value = "波束号集合")
    private List<Integer> spotBeamIdList;


}
