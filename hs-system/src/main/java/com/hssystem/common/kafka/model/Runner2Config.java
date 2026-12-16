package com.hssystem.common.kafka.model;

import com.hssystem.dto.bganAttack.AdsorptionUserDTO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@ApiModel(value="Ⅱ型模式启动服务")
@Data
public class Runner2Config {

    private String ipv4AddressGateware;

    private String primaryDNSServerAddress;

    private String secondaryDNSServerAddress;

    private Integer globalFreq;

    private Double sateLocation;

    private Integer satelliteId;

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
