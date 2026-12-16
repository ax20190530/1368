package com.hssystem.service.system;

import com.alibaba.fastjson.JSONObject;
import com.hssystem.common.kafka.model.BearTypeDataSendInfo;
import com.hssystem.common.kafka.model.BearTypeSimStatus;
import com.hssystem.common.kafka.model.FPGADataSaveInfo;
import com.hssystem.dto.system.DataCollectDTO;
import com.hssystem.model.bganAttack.FecDataHistory;
import com.hssystem.vo.system.BasicConfigVO;
import com.hssystem.vo.system.FPGAProcessInfoVO;
import com.hssystem.vo.system.SendDataByBearTypeStatusVO;
import com.hssystem.vo.system.StationConfigVO;
import org.springframework.web.multipart.MultipartFile;

public interface DevOpsService {

    /**
     * 开始FPGA数据存盘
     * @param dataCollectDTO 数据存盘配置信息
     * @return 发送数据采集指令是否成功
     */
    boolean startCollectData(DataCollectDTO dataCollectDTO);

    /**
     * 停止FPGA数据存盘
     * @return 发送停止数据采集指令是否成功
     */
    boolean stopCollectData();

    /**
     * 获取FPGA数据存盘状态
     */
    FPGADataSaveInfo getCollectDataStatus();


    /**
     * 上传文件
     * @param file 上传的FEC数据文件
     * @param bearTypeId 载荷类型ID
     * @return 上传的文件内容
     */
    FecDataHistory uploadFileForBearType(MultipartFile file, Integer bearTypeId);

    /**
     * 验证不同载荷类型的生成和发射
     * @return 启动发送数据指令写入kafka否成功
     */
    boolean startSendDataByBearType(BearTypeDataSendInfo bearTypeDataSendInfo);

    /**
     * 停止发射任务
     * @return 发送停止指令是否成功
     */
    boolean stopSendDataByBearType();

    /**
     * 获取按照载荷类型发射状态
     * @return
     */
    SendDataByBearTypeStatusVO getSendDataByBearTypeStatus();

    /**
     * 清除发送数据日志
     */
    void clearSendDataByBearTypeLog();

    /**
     * 更新发射状态
     * @return 发送停止指令是否成功
     */
    boolean updateStatusForSendDataByBearType(BearTypeSimStatus bearTypeSimStatus);



    /**
     * 上传FPGA载荷bit文件和通道信息文件
     * @param file
     * @return
     */
    FPGAProcessInfoVO uploadBitFileAndPrase(MultipartFile file);

    /**
     * 获取FGPA载荷 通道配置信息
     * @return
     */
    FPGAProcessInfoVO getFPGAProcessConfigInfo();

    /**
     * 获取系统当前基本配置
     * 1. 工作模式： I， II， III
     * 2. 信号链路配置
     * @return
     */
    BasicConfigVO getBasicConfig();


    /**
     * 修改系统基本配置信息
     * @param basicConfig 基本配置信息
     * @return 操作是否成功
     */
    boolean updateBasicConfig(BasicConfigVO basicConfig);

    boolean updateStationConfig(StationConfigVO stationConfigVO);

    void handleStationConfig(JSONObject jo, Integer payloadType);

    String getTrainingMode();

    String setTrainingMode(String trainingMode);

    String getSpotBeamControlMode();

    String setSpotBeamControlMode(String spotBeamControlMode);

    Integer getSendHsStatusTime();
}
