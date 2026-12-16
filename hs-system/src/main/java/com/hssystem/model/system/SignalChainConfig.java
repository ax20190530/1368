package com.hssystem.model.system;

import io.swagger.annotations.ApiModel;
import lombok.Data;

/**
 * 信号链路配置信息
 */
@ApiModel(value="SignalChainConfig对象", description="信号链路配置信息")
@Data
public class SignalChainConfig {
    /**
     * 功放IP地址
     */
    String amplifierIpAddr;

    /**
     * 功放开关
     */
    boolean isOpen;

    /**
     * L上衰减
     */
    double rxRetGain;

    /**
     * 发射链路衰减
     */
    double txGain;

    /**
     * 伺服IP地址
     */
    String serverIpAddr;
}
