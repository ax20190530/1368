package com.hssystem.common.kafka.model;

import lombok.Data;

@Data
public class FPGAChannelConfigVO {

    // 全球波束 Global
    private Integer maxRecvGlobalFPGAChannelNum;
    // 前向区域 FwdRegion
    private Integer maxRecvFwdRegionalFPGAChannelNum;
    // 前向窄点 FwdNarrow
    private Integer maxRecvFwdNarrowFPGAChannelNum;
    // 反向区域 RetRegion
    private Integer maxRecvRetRegionalFPGAChannelNum;
    // 反向窄点 RetNarrow
    private Integer maxRecvRetNarrowFPGAChannelNum;
    // 反向SBB RetSBB
    private Integer maxRecvRetNarrowSBBFPGAChannelNum;
    // 反向HDRRetHDR
    private Integer maxRecvRetHDRFPGAChannelNum;
    // 频谱分析
    private Integer fft;

}
