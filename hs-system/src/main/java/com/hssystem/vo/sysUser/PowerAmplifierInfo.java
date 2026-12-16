package com.hssystem.vo.sysUser;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.Data;

@Data
public class PowerAmplifierInfo {

    @JSONField(name = "GFSJ")
    private Double GFSJ;
    @JSONField(name = "JSSJ")
    private Integer JSSJ;
    private String ip;
    private Integer port;
    @JSONField(name = "TR")
    private Integer TR;
    private String name;

    @JSONField(name = "AD0Gain")
    private Integer AD0Gain;

    @JSONField(name = "AD1Gain")
    private Integer AD1Gain;

    @JSONField(name = "DAGain")
    private Integer DAGain;

    @JSONField(name = "DAMax")
    private Integer DAMax;



}
