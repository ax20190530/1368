package com.hssystem.scheduled;

import com.hssystem.model.bgan.BDeviceInfo;
import com.hssystem.model.bgan.SignalData;
import com.hssystem.model.bgan.SimCardInfo;
import com.hssystem.model.bgan.TargetInfo;
import com.hssystem.service.bgan.BDeviceInfoService;
import com.hssystem.service.bgan.SimCardInfoService;
import com.hssystem.service.bgan.TargetInfoService;
import com.hssystem.service.bgan.impl.SignalDataServiceImpl;
import com.hssystem.utils.BeanUtils;
import com.hssystem.utils.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;

@Slf4j
@Component
public class TargetSignalHandleThread {

    @Resource
    private TargetInfoService targetInfoService;
    @Resource
    private BDeviceInfoService bDeviceInfoService;
    @Resource
    private SimCardInfoService simCardInfoService;


//    @Scheduled(cron = "0/30 * * * * *")
    @Scheduled(fixedDelay = 30000)
    public void handle() {
        // 获取数组
        Map<String, SignalData> signalDataMap = SignalDataServiceImpl.getAndClearSignalDataMap();
        if(Objects.isNull(signalDataMap)){
            return;
        }

        List<SignalData> signalDataList = new ArrayList<>(signalDataMap.values());

        List<TargetInfo> targetInfos = BeanUtils.copBeanList(signalDataList, TargetInfo.class);

        long beginTime = new Date().getTime();
        try {
            targetInfoService.saveOrUpdateBatch(targetInfos);
        } catch (Exception e) {
            log.error("目标信令更新插入发生异常！！！！！！！！！！！");
        }
        long endTime = new Date().getTime();
        log.info("-----------------更新目标信令耗时：{}ms,更新数据条数：{}", (endTime - beginTime),targetInfos.size());

        handleDevice(signalDataList);

        handleSimCard(signalDataList);
    }


    private void handleDevice(List<SignalData> signalDataList) {

        long beginTime = new Date().getTime();
        Map<String, SignalData> imeiSignalData = new HashMap<>();

        signalDataList.stream().filter(item -> StringUtils.isNotEmpty(item.getImei()))
                .filter(item -> StringUtils.isNotEmpty(item.getImeisv()) || item.getUeClass() != null).forEach(item -> {
                    imeiSignalData.put(item.getImei(), item);
                });

        List<SignalData> imeiList = new ArrayList<>(imeiSignalData.values());
        if (imeiList.size() <= 0) {
            return;
        }
        List<BDeviceInfo> deviceInfos = BeanUtils.copBeanList(imeiList, BDeviceInfo.class);
        bDeviceInfoService.saveOrUpdateBatch(deviceInfos);
        long endTime = new Date().getTime();

        log.info("-----------------更新IMEI耗时：{}ms，更新数据条数：{}", (endTime - beginTime),deviceInfos.size());
    }

    private void handleSimCard(List<SignalData> signalDataList) {
        long beginTime = new Date().getTime();


        Map<String, SignalData> imsiSignalDataMap = new HashMap<>();

        signalDataList.stream().filter(item -> StringUtils.isNotEmpty(item.getImsi()))
                .filter(item -> item.getSatelliteId() != null || item.getSpotBeamId() != null)
                .forEach(item -> {
                    imsiSignalDataMap.put(item.getImsi(), item);
                });

        List<SignalData> simiList = new ArrayList<>(imsiSignalDataMap.values());
        if (simiList.size() <= 0) {
            return;
        }
        List<SimCardInfo> simCardInfos = BeanUtils.copBeanList(simiList, SimCardInfo.class);
        long endTime = new Date().getTime();
        try {
            simCardInfoService.saveOrUpdateBatch(simCardInfos);
        } catch (Exception e) {
        }
        log.info("-----------------更新IMSI耗时：{}ms，更新数据条数：{}", (endTime - beginTime),simCardInfos.size());
    }
}
