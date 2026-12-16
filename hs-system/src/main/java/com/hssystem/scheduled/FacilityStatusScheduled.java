package com.hssystem.scheduled;

import com.alibaba.fastjson.JSONObject;
import com.hssystem.common.kafka.model.ADDAInfo;
import com.hssystem.common.kafka.model.ChipInfo;
import com.hssystem.common.kafka.model.MachineInfo;
import com.hssystem.common.kafka.model.ServiceInfo;
import com.hssystem.model.sysUser.FacilityStatusHistory;
import com.hssystem.model.system.SignalChainStatus;
import com.hssystem.service.sysUser.FacilityStatusHistoryService;
import com.hssystem.service.system.SystemMonitorService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
@Slf4j
public class FacilityStatusScheduled {

    @Resource
    private SystemMonitorService systemMonitorService;
    @Resource
    private FacilityStatusHistoryService facilityStatusHistoryService;


//    @Scheduled(cron = "0 */5 * * * *")
    @Scheduled(fixedDelay = 5 * 60 * 1000)
    public void getStatus(){
        log.info("定时存入状态信息！");
        List<FacilityStatusHistory> facilityStatusHistories = new ArrayList<>();
        // 获取信号链路状态
        List<SignalChainStatus> signalChainStatus = systemMonitorService.getSignalChainStatus();
        FacilityStatusHistory item1 = new FacilityStatusHistory();
        item1.setName("信号链路状态");
        item1.setStatusInfo(JSONObject.toJSONString(signalChainStatus));
        facilityStatusHistories.add(item1);

        // 获取芯片状态
        List<ChipInfo> chainStatusList = systemMonitorService.getChipStatus();
        FacilityStatusHistory item2 = new FacilityStatusHistory();
        item2.setName("芯片状态");
        item2.setStatusInfo(JSONObject.toJSONString(chainStatusList));
        facilityStatusHistories.add(item2);

        // 获取设备状态
        Map<String, MachineInfo> machineInfoMap = systemMonitorService.getMachineInfoMap();
        FacilityStatusHistory item3 = new FacilityStatusHistory();
        item3.setName("设备状态");
        item3.setStatusInfo(JSONObject.toJSONString(machineInfoMap));
        facilityStatusHistories.add(item3);

        // 获取服务状态
        Map<String, ServiceInfo> serviceInfoMap = systemMonitorService.getServiceStatus();
        FacilityStatusHistory item4 = new FacilityStatusHistory();
        item4.setName("服务状态");
        item4.setStatusInfo(JSONObject.toJSONString(serviceInfoMap));
        facilityStatusHistories.add(item4);

        // ADDA信息
        ADDAInfo addaInfo = systemMonitorService.getAddaInfo();
        FacilityStatusHistory item5 = new FacilityStatusHistory();
        item5.setName("ADDA信息");
        item5.setStatusInfo(JSONObject.toJSONString(addaInfo));
        facilityStatusHistories.add(item5);

        facilityStatusHistoryService.saveBatch(facilityStatusHistories);

    }
}
