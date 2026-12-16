package com.hssystem.dto.bganAttack;

import com.alibaba.fastjson.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.hssystem.validation.bganAttack.UpdateRunnerGroup;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;
import java.util.List;

/**
 * <p>
 * 攻击模式运行记录信息， 包括攻击启停时间， 以及攻击时设备所在位置信息， 配置信息等等
 * </p>
 *
 * @author xxxx
 * @since 2024-07-04
 */
@ApiModel(value = "AttackRunnerDTO对象", description = "攻击模式运行记录信息， 包括攻击启停时间， 以及攻击时设备所在位置信息， 配置信息等等")
@Data
public class AttackRunnerDTO implements Serializable {

    @ApiModelProperty(value = "攻击运行ID")
    @NotBlank(message = "攻击运行ID不能为空", groups = { UpdateRunnerGroup.class })
    private String runnerId;

    private String ipv4AddressGateware;

    private String primaryDNSServerAddress;

    private String secondaryDNSServerAddress;

    @ApiModelProperty(value = "卫星ID Ⅲ型启动需要")
    private Integer satelliteId;

    private Integer globalFreq;

    private Double sateLocation;

    @ApiModelProperty(value = "区域波束前向频率 Ⅱ型启动需要")
    private Integer regionalFreq;

    @ApiModelProperty(value = "区域波束ID Ⅱ型启动需要")
    private Integer regionalSpotBeamId;

    @ApiModelProperty(value = "区域反向频率列表 Ⅱ型启动需要")
    private List<Integer> regionalRetFreq;

    @ApiModelProperty(value = "窄点波束前向频率 Ⅱ型启动需要")
    private Integer narrowFreq;

    @ApiModelProperty(value = "窄点波束ID Ⅱ型启动需要")
    private Integer narrowSpotBeamId;

    @ApiModelProperty(value = "窄点反向频率列表 Ⅱ型启动需要")
    private List<Integer> narrowRetFreq;

//    @ApiModelProperty(value = "吸附用户列表")
//    private List<AdsorptionUserDTO> adsorptionUser;

}
