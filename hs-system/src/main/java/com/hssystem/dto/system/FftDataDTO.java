package com.hssystem.dto.system;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class FftDataDTO {


    /**
     * FFT设置参数
     */
    @ApiModelProperty(value = "FFT请求编号")
    private Integer fftReqNum;

    @ApiModelProperty(value = "FFT输出(0-关闭FFT输出 1-打开FFT输出)")
    private Integer fftOutput;

    @ApiModelProperty(value = "FFT输出时间间隔(毫秒)")
    private Integer outputInterval;
}