package com.hssystem.common.task;


import com.hssystem.common.constant.RunnerConstants;
import com.hssystem.common.enums.AppModular;
import com.hssystem.common.kafka.model.ServiceInfo;
import com.hssystem.common.redis.RedisCache;
import com.hssystem.service.bgan.SatelliteInfoService;
import com.hssystem.service.bgan.SatelliteService;
import com.hssystem.service.bgan.SpotBeamConfSourceService;
import com.hssystem.service.bganAttack.AttackRunnerService;
import com.hssystem.service.bganAttack.EstimateService;
import com.hssystem.service.bganAttack.TaskService;
import com.hssystem.service.common.CommonService;
import com.hssystem.service.sysUser.SysConfigService;
import com.hssystem.service.system.SystemMonitorService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

import javax.annotation.PreDestroy;
import javax.annotation.Resource;
import java.util.Objects;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import static com.hssystem.common.constant.TaskConstants.SYS_STATUS;
import static com.hssystem.common.ws.WsServerEndpoint.sendJsonToString;
import static com.hssystem.common.ws.WsServerEndpoint.sendStringMessageAll;

@Component
@Slf4j
public class TimerTask implements ApplicationListener<ApplicationReadyEvent> {

    private ScheduledExecutorService attackScheduler;//攻击计时器

    private ScheduledExecutorService estimateScheduler;//评估计时器

    @Resource
    AttackRunnerService attackRunnerService;

    @Resource
    TaskService taskService;

    @Resource
    EstimateService estimateService;

    @Resource
    SatelliteService satelliteService;

    @Resource
    SatelliteInfoService satelliteInfoService;

    @Resource
    SpotBeamConfSourceService spotBeamConfSourceService;

    @Resource
    SystemMonitorService systemMonitorService;

    @Resource
    CommonService commonService;

    @Resource
    private SysConfigService sysConfigService;

    @Resource
    RedisCache redisCache;

    @Override
    public void onApplicationEvent(ApplicationReadyEvent event){
        initRedisData();
        initJavaConfig();
        createAttackTimer();
        createSysTimer();
        createEstimateTimer();
    }

    public void createAttackTimer() {
        log.info("攻击计时器启动");
        attackScheduler = Executors.newScheduledThreadPool(1);
        attackScheduler.scheduleAtFixedRate(()->{
            try {
                // 验证模式启停状态
                attackRunnerService.verifyRunnerStatus();
                if (Objects.equals(sysConfigService.getWorkModel(), RunnerConstants.WORKING_MODE_1)){
                    taskService.verifyTaskStatusI();
                    taskService.commandInstructTaskList();
                }else {
                    taskService.verifyTaskStatusII();
                }
            }catch (Exception e){
                log.error("AttackTimer Exception",e);
            }
        }, 0, 5, TimeUnit.SECONDS);
    }

    public void createSysTimer() {
        log.info("系统心跳启动");
        attackScheduler = Executors.newScheduledThreadPool(1);
        attackScheduler.scheduleAtFixedRate(()->{
            try {
                if (!Objects.equals(sysConfigService.getWorkModel(), RunnerConstants.WORKING_MODE_1)){
                    estimateService.estimateTaskStatus();
                }
                sendStringMessageAll(sendJsonToString(SYS_STATUS, commonService.getTime(), null, null), false);
            }catch (Exception e){
                log.error("AttackTimer Exception",e);
            }
        }, 0, 1, TimeUnit.SECONDS);
    }

    public void createEstimateTimer() {
        if (Objects.equals(sysConfigService.getWorkModel(), RunnerConstants.WORKING_MODE_1)) {
            return;
        }
        log.info("评估计时器启动");
        estimateScheduler = Executors.newScheduledThreadPool(1);
        estimateScheduler.scheduleAtFixedRate(() -> {
            try {
                estimateService.estimateTaskStatus();
                sendStringMessageAll(sendJsonToString(SYS_STATUS, commonService.getTime(), null, null), false);
            } catch (Exception e) {
                log.error("EstimateTimer Exception", e);
            }
        }, 0, 1, TimeUnit.SECONDS);
    }

    public void initRedisData(){
        log.info("初始化redis内枚举的数据");
        spotBeamConfSourceService.getList();
        satelliteInfoService.getList();
        satelliteService.getListVO();
    }

    public void initJavaConfig(){
        ServiceInfo weaponTaskManager = new ServiceInfo(AppModular.WEAPON_TASK_MANAGER);
        systemMonitorService.restartService(weaponTaskManager);
        ServiceInfo bganDataRestore = new ServiceInfo(AppModular.DATA_RESTORE);
        systemMonitorService.restartService(bganDataRestore);
    }

    @PreDestroy
    public void clearAllTimer() {
        clearAttackTimer();
        clearEstimateTimer();
        redisCache.deleteAll();
    }

    public void clearAttackTimer() {
        log.info("攻击计时器停止");
        if (Objects.isNull(attackScheduler)) return;
        attackScheduler.shutdown();
        try {
            if (!attackScheduler.awaitTermination(60, TimeUnit.SECONDS)) {
                attackScheduler.shutdownNow();
            }
        } catch (InterruptedException e) {
            attackScheduler.shutdownNow();
        }
    }

    public void clearEstimateTimer() {
        log.info("评估计时器停止");
        if (Objects.isNull(estimateScheduler)) return;
        estimateScheduler.shutdown();
        try {
            if (!estimateScheduler.awaitTermination(60, TimeUnit.SECONDS)) {
                estimateScheduler.shutdownNow();
            }
        } catch (InterruptedException e) {
            estimateScheduler.shutdownNow();
        }
    }
}
