package com.hssystem.common.kafka.service;

import com.hssystem.common.enums.PayloadType;
import com.hssystem.common.kafka.model.*;

public interface ProducerService {

    Boolean sendMessageByTop(String top,String message);

    Boolean command(Producer producer);

    Boolean commandControlChannel(ControlChannel controlChannel);

    Boolean commandControlSpotBeam(ControlSpotBeam controlSpotBeam);

    Boolean commandAttackMode(AttackMode attackMode);

    Boolean commandStation(StationConfig stationConfig);

    Boolean commandFFT(FFTConfig fftConfig);

    Boolean commandTask(SendTask sendTask);

    Boolean commandSafetyParam(SimulateUserParamResp simulateUserParamResp);

    /**
     * 发送FPGA数据存盘指令给运维运控
     * @param fpgaDataSaveInfo  需要存盘的数据类型和通道列表
     * @return 命令下发成功或失败
     */
    Boolean commandFPGADaTa(FPGADataSaveInfo fpgaDataSaveInfo);

    /**
     * 将载荷能力验证发送指令发送给装填瞄准
     * @param bearTypeDataSendInfo
     * @return
     */
    Boolean commandBearTypeData(BearTypeDataSendInfo bearTypeDataSendInfo);

    /**
     * 按照参数，给指定主题，key发送数据
     * @param topic
     * @param key
     * @param payloadType
     * @param payload
     * @return
     */
    boolean publishCommand(String topic, String key, PayloadType payloadType, Object payload);
}
