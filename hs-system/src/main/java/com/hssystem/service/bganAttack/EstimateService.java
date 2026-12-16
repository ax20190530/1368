package com.hssystem.service.bganAttack;

import com.hssystem.model.bgan.SignalData;

public interface EstimateService {

    /**
     * 评估任务是否可以执行
     */
    void estimateTaskStatus();

    void estimateTaskSignalData(SignalData signalData);

}
