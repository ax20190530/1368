package com.hssystem.common.enums;

/**
 * FPGA 信号处理数据类型
 */
public enum FPGAProcessDataType {

    /**
     * DDC数据
     */
    DDC (0x00),

    /**
     * 检测数据
     */
    DETECT (0x01),

    /**
     * 解调数据
     */
    DEMODULATE (0x02),

    /**
     * 译码数据
     */
    DECODE (0x03),

    /**
     * FFT数据
     */
    FFT (0x04);

    private Integer type;

    FPGAProcessDataType(Integer type) {
        this.type = type;
    }

    public Integer getType(){
        return type;
    }
}
