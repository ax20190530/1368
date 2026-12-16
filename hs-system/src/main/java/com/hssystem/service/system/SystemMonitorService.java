package com.hssystem.service.system;

import com.alibaba.fastjson.JSONObject;
import com.hssystem.common.enums.AppModular;
import com.hssystem.common.kafka.model.ADDAInfo;
import com.hssystem.common.kafka.model.ChipInfo;
import com.hssystem.common.kafka.model.MachineInfo;
import com.hssystem.common.kafka.model.ServiceInfo;
import com.hssystem.model.system.FleetAntennaStatus;
import com.hssystem.model.system.SignalChainStatus;

import java.util.List;
import java.util.Map;

public interface SystemMonitorService {
    /**
     * 获取信号链路状态
     * @return
     */
    List<SignalChainStatus> getSignalChainStatus();


    /**
     * 获取天线状态
     * @return
     */
    List<FleetAntennaStatus> getFleetAntennaStatus();

    /**
     * 获取芯片电压温度等信息
     * @return
     */
    List<ChipInfo> getChipStatus();

    ADDAInfo getAddaInfo();

    /**
     * 获取服务状态
     * @return
     */
    Map<String, MachineInfo> getMachineInfoMap();

    /**
     * 获取各个服务运行状态
     * @return
     */
    Map<String, ServiceInfo>  getServiceStatus();

    /**
     * 启动服务
     * @param serviceInfo
     * @return
     */
    boolean startService(ServiceInfo serviceInfo);

    /**
     * 启动服务
     * @param serviceInfo
     * @return
     */
    boolean stopService(ServiceInfo serviceInfo);

    /**
     * 重启服务
     * @param serviceInfo
     * @return
     */
    boolean restartService(ServiceInfo serviceInfo);

    /**
     * 更新服务运行状态
     * @param appModular 服务名称
     * @param object   服务状态信息
     * @return
     */
    boolean updateServiceStatus(AppModular appModular, JSONObject object);

    /**
     * 检查电压温度情况
     * @param chipInfoList
     */
    void updateTemperatureAndVoltageStatus(List<ChipInfo> chipInfoList);

    /**
     * 检查系统运行情况
     * @param machineInfoList
     */
    void updateMachineStatus(List<MachineInfo> machineInfoList);

    void updateSignalChainStatus(List<SignalChainStatus> signalChainStatusList);

    void handleAddaInfo(ADDAInfo addaInfo);

    void handlePowerAmplifier(List<SignalChainStatus> signalChainStatusList);

    void handleFleetAntenna(List<FleetAntennaStatus> fleetAntennaStatusList);

    /**
     * 查询系统状态 1-正常,0-异常
     * @return
     */
    Integer getHsStatus();
}
