package com.hssystem.common.kafka.model;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.Data;

@Data
public class StationConfigResp {

    @JSONField(name = "GFSJ")
    private Double GFSJ;

    @JSONField(name = "JSSJ")
    private Integer JSSJ;

    private Integer ad0RecvAttenuation;

    private Integer ad1RecvAttenuation;

    private Integer da0SendAttenuation;

    private Integer da1SendAttenuation;

}
