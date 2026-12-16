package com.hssystem.model.sysUser;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import static com.hssystem.common.constant.FftConstants.*;

@Data
@Slf4j
public class FftSetting {

    @ApiModelProperty(value = "控制最大点数的阶数")
    private Integer granularityOrder;
    @ApiModelProperty(value = "展示点数")
    private Integer granularity;
    @ApiModelProperty(value = "中心频点(Hz)")
    private Integer centerFreq;
    @ApiModelProperty(value = "带宽(Hz)")
    private Integer bandwidth;
    @ApiModelProperty(value = "物理通道")
    private Integer channelNo;
    @ApiModelProperty(value = "FFT输出(0-关闭FFT输出 1-打开FFT输出)")
    private Integer fftOutput;
    @ApiModelProperty(value = "时间间隔40ms")
    private Integer outputInterval;
    @ApiModelProperty(value = "上电平")
    private Integer maxY;
    @ApiModelProperty(value = "下电平")
    private Integer minY;
    @ApiModelProperty(value = "最小频点")
    private Integer minX;
    @ApiModelProperty(value = "最大频点")
    private Integer maxX;
    @ApiModelProperty(value = "推送最小值")
    private Boolean pushMinFFT;
    @ApiModelProperty(value = "推送最大值")
    private Boolean pushMaxFFT;
    @ApiModelProperty(value = "推送平均值")
    private Boolean pushAvaFFT;
    @ApiModelProperty(value = "会话ID")
    private String sessionId;

    public static Integer getCenterFreq(Integer channelNo){
        if (AD_0.equals(channelNo))return CENTER_FREQ_AD_0;
        if (AD_1.equals(channelNo))return CENTER_FREQ_AD_1;
        return CENTER_FREQ_AD_0;
    }

    public FftSetting initFftSetting(String sessionId) {
        this.granularityOrder = 15;
        this.granularity = 1024;
        this.centerFreq = 1538500000;
        this.bandwidth = 60480000;
        this.channelNo = 0;
        this.fftOutput = 1;
        this.outputInterval = 40;
        this.maxY = 100;
        this.minY = -100;
        this.minX = centerFreq - bandwidth / 2;
        this.maxX = centerFreq + bandwidth / 2;
        this.pushMinFFT = false;
        this.pushMaxFFT = false;
        this.pushAvaFFT = false;
        this.sessionId = sessionId;

        return this;
    }
}
