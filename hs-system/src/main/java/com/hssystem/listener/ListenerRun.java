package com.hssystem.listener;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.hssystem.common.constant.ConfigKeyConstants;
import com.hssystem.common.constant.KafkaConstants;
import com.hssystem.common.constant.RedisConstants;
import com.hssystem.common.kafka.service.ProducerService;
import com.hssystem.common.redis.RedisCache;
import com.hssystem.dto.sysUser.DataManageDTO;
import com.hssystem.model.bgan.SignalData;
import com.hssystem.model.sysUser.BackupsTask;
import com.hssystem.service.bgan.SignalDataService;
import com.hssystem.service.sysUser.BackupsTaskService;
import com.hssystem.service.sysUser.SysConfigService;
import com.hssystem.service.system.DevOpsService;
import com.hssystem.service.system.SystemMonitorService;
import com.hssystem.utils.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;

import static com.hssystem.common.ws.WsServerEndpoint.sendJsonToString;
import static com.hssystem.common.ws.WsServerEndpoint.sendStringMessageAll;

@Slf4j
@Component
public class ListenerRun implements ApplicationRunner {

    @Resource
    private RedisCache redisCache;
    @Resource
    private SysConfigService sysConfigService;
    @Resource
    private BackupsTaskService backupsTaskService;
    @Resource
    private SignalDataService signalDataService;
    @Resource
    private ProducerService producerService;
    @Resource
    private SystemMonitorService systemMonitorService;
    @Resource
    private DevOpsService devOpsService;


    @Override
    public void run(ApplicationArguments args) {
        // 初始化训练模式
        devOpsService.getTrainingMode();
        // 初始化波束控制模式
        devOpsService.getSpotBeamControlMode();

        this.initDataManageTimeConfig();

        this.initBackupTask();

        this.initSendHeartBeat();

//        // 推送信令数据
//        sendSignalData();
    }

    public void initDataManageTimeConfig() {
        String sysConfig = sysConfigService.getValue(ConfigKeyConstants.DATA_MANAGE_KEY);
        DataManageDTO dataManageDTO = new DataManageDTO();
        if (StringUtils.isNotEmpty(sysConfig)) {
            dataManageDTO = JSONObject.parseObject(sysConfig, DataManageDTO.class);
        }
        log.info("初始化数据管理缓存!");
        dataManageDTO.setMessageSaveTime(dataManageDTO.getMessageSaveTime() != null ? dataManageDTO.getMessageSaveTime() : 30);
        dataManageDTO.setSignalSaveTime(dataManageDTO.getSignalSaveTime() != null ? dataManageDTO.getSignalSaveTime() : 7);
        dataManageDTO.setAttackSaveTime(dataManageDTO.getAttackSaveTime() != null ? dataManageDTO.getAttackSaveTime() : 30);
        dataManageDTO.setLogSaveTime(dataManageDTO.getLogSaveTime() != null ? dataManageDTO.getLogSaveTime() : 30);
        dataManageDTO.setIsUse(dataManageDTO.getIsUse() != null ? dataManageDTO.getIsUse() : 0);
        sysConfigService.setDataManageTimeConfig(dataManageDTO);
    }

    /**
     * 初始化备份任务
     */
    public void initBackupTask(){
        LambdaUpdateWrapper<BackupsTask> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(BackupsTask::getStatus,1)
                .set(BackupsTask::getStatus,3);
        backupsTaskService.update(wrapper);
    }

    public void sendSignalData() {
        List<SignalData> list = signalDataService.list();
        try {
            new Thread(() -> {
                int num = 0;
                while (true) {
                    for (SignalData signalData : list) {
                        sendStringMessageAll(sendJsonToString(0x10, signalData, null, null), false);
                        try {
                            Thread.sleep(1);
                        } catch (Exception e) {
                        }

                        log.info("发送数据第:{}条", num);
                        num++;
                    }
                }
            }).start();
        } catch (Exception e) {

        }
    }


    /**
     * 发送系统状态心跳
     */
    public void initSendHeartBeat(){
        try {
            new Thread(() -> {
                while (true) {
                    Integer sleepTime = devOpsService.getSendHsStatusTime();
                    Integer hsStatus = systemMonitorService.getHsStatus();
                    producerService.sendMessageByTop(KafkaConstants.HS_SYSTEM_STATUS_KEY,hsStatus.toString());
                    try {
                        Thread.sleep((sleepTime == 0 ? 10 : sleepTime) * 1000);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }).start();
        } catch (Exception e) {

        }




    }




}
