package com.hssystem.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

@Configuration
@Component
@Data
public class FFTDataConfig {

    @Value("${fft.center-freq}")
    private Integer fftCenterFreq;
    @Value("${fft.bandwidth}")
    private Integer fftBandwidth;
    @Value("${fft.sample-num}")
    private Integer fftSampleNum;

    private static FFTDataConfig instance = null;

}