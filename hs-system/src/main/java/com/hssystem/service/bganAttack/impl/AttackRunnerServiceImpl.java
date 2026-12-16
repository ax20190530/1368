package com.hssystem.service.bganAttack.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hssystem.common.constant.KafkaConstants;
import com.hssystem.common.constant.RedisConstants;
import com.hssystem.common.kafka.model.*;
import com.hssystem.common.kafka.service.ProducerService;
import com.hssystem.common.redis.RedisCache;
import com.hssystem.dto.bganAttack.AttackRunnerDTO;
import com.hssystem.mapper.bganAttack.AttackRunnerMapper;
import com.hssystem.model.bgan.DeviceLocation;
import com.hssystem.model.bganAttack.AttackRunner;
import com.hssystem.model.bganAttack.RunnerScheduledFuture;
import com.hssystem.service.bgan.DeviceLocationService;
import com.hssystem.service.bgan.SatelliteInfoService;
import com.hssystem.service.bgan.SatelliteService;
import com.hssystem.service.bgan.SpotBeamConfService;
import com.hssystem.service.bganAttack.*;
import com.hssystem.service.sysUser.SafetyParamConfigService;
import com.hssystem.service.system.DevOpsService;
import com.hssystem.utils.StringUtils;
import com.hssystem.vo.bgan.SatelliteVO;
import com.hssystem.vo.bgan.SpotBeamConfVO;
import com.hssystem.vo.bganAttack.AttackRunnerVO;
import com.hssystem.vo.bganAttack.TaskVO;
import com.hssystem.vo.system.BasicConfigVO;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import static com.hssystem.common.constant.KafkaConstants.*;
import static com.hssystem.common.constant.KafkaConstants.ATTACK_RUNNER_STOP;
import static com.hssystem.common.constant.LoggerConstants.SYS_USER;
import static com.hssystem.common.constant.MsgConstants.*;
import static com.hssystem.common.constant.RedisConstants.TASK_REC_RUN_LIST;
import static com.hssystem.common.constant.KafkaConstants.ATTACK_RUNNER;
import static com.hssystem.common.constant.RunnerConstants.*;
import static com.hssystem.common.constant.SqlConstants.LIMIT_1;
import static com.hssystem.common.ws.WsServerEndpoint.sendJsonToString;
import static com.hssystem.common.ws.WsServerEndpoint.sendStringMessageAll;
import static com.hssystem.utils.CommonUtils.generationTimeId;
import static com.hssystem.utils.ConvertUtils.jsonStrToClass;
import static com.hssystem.utils.FastJsonUtil.fastJsonToString;
import static com.hssystem.utils.FastJsonUtil.stringToFastJson;

/**
 * <p>
 * 攻击模式运行记录信息， 包括攻击启停时间， 以及攻击时设备所在位置信息， 配置信息等等 服务实现类
 * </p>
 *
 * @author xxxx
 * @since 2024-07-04
 */
@Service
@Slf4j
public class AttackRunnerServiceImpl extends ServiceImpl<AttackRunnerMapper, AttackRunner> implements AttackRunnerService {

    Logger logger = LoggerFactory.getLogger(SYS_USER);

    @Resource
    AttackRunnerMapper mapper;

    @Resource
    ProducerService producerService;

    @Resource
    SpotBeamConfService spotBeamConfService;

    @Resource
    SatelliteService satelliteService;

    @Resource
    SatelliteInfoService satelliteInfoService;

    @Resource
    AttackRunnerStatusService attackRunnerStatusService;

    @Resource
    TaskService taskService;

    @Resource
    DevOpsService devOpsService;

    @Resource
    AdsorbUserService adsorbUserService;

    @Resource
    DeviceLocationService deviceLocationService;

    @Resource
    TxSignalDataService txSignalDataService;

    @Resource
    SafetyParamConfigService safetyParamConfigService;

    @Resource
    RedisCache redisCache;

    RunnerScheduledFuture runnerScheduledFuture = null;


    @Override
    public AttackRunner get() {
        BasicConfigVO basicConfig = devOpsService.getBasicConfig();
        LambdaQueryWrapper<AttackRunner> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(AttackRunner::getCreateTime).last(LIMIT_1);
        wrapper.eq(AttackRunner::getWorkingMode, basicConfig.getWorkingMode());
        wrapper.ne(AttackRunner::getStatus, ATTACK_STATUS_STOP);
        return mapper.selectOne(wrapper);
    }

    @Override
    public AttackRunnerVO getVO() {
        AttackRunner runner = get();
        if (StringUtils.isNull(runner)) return getDefaultRunner();
        return convertVO(runner);
    }

    @Override
    public AttackRunner getRec() {
        LambdaQueryWrapper<AttackRunner> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(AttackRunner::getCreateTime).last(LIMIT_1);
        wrapper.eq(AttackRunner::getWorkingMode, WORKING_MODE_4);
        wrapper.ne(AttackRunner::getStatus, ATTACK_STATUS_STOP);
        return mapper.selectOne(wrapper);
    }

    public void createRecRunner() {
        Date nowDate = new Date();
        AttackRunner runner = new AttackRunner(generationTimeId(nowDate),nowDate,WORKING_MODE_4,ATTACK_STATUS_RUNNING);

        DeviceLocation location = deviceLocationService.get();
        if (Objects.nonNull(location)){
            runner.setLongitude(location.getLongitude());
            runner.setLatitude(location.getLatitude());
        }

        mapper.insert(runner);
        taskService.getRecTaskExecute();
    }

    public void finishRecRunner() {
        AttackRunner runner = this.getRec();
        if (Objects.isNull(runner))return;
        runner.setEndTime(new Date());
        runner.setStatus(ATTACK_STATUS_STOP);
        mapper.updateById(runner);
        taskService.deleteRecTaskExecute();
        taskService.suspendAllTask(WORKING_MODE_4);
        redisCache.deleteObject(TASK_REC_RUN_LIST);
        sendStringMessageAll(sendJsonToString(ISSUE_TASK_TOPIC,null,null,null),false);
    }

    @Override
    public KafkaRunnerStatus getKafkaRunnerStatus() {
        return redisCache.getCacheObject(RedisConstants.REDIS_KAFKA_ATTACK_STATUS);
    }

    @Override
    public Integer getRunWorkingMode() {
        KafkaRunnerStatus runner = this.getKafkaRunnerStatus();
        if (Objects.isNull(runner)) return null;
        if (ATTACK_START.equals(runner.getStatus())) return runner.getAttackRunnerType();
        return null;
    }

    public Integer getWorkingMode() {
        BasicConfigVO basicConfig = devOpsService.getBasicConfig();
        if (StringUtils.isNull(basicConfig)) return null;
        return basicConfig.getWorkingMode();
    }

    @Override
    public AttackRunnerVO saveRunner(AttackRunnerDTO dto) {
        KafkaRunnerStatus attackStatus = getKafkaRunnerStatus();
        if (StringUtils.isNull(attackStatus)) {
            return getDefaultRunner();
        }
        Integer workingMode = getWorkingMode();
        if (StringUtils.isNull(workingMode)) return null;
        AttackRunnerVO vo = new AttackRunnerVO();
        Date nowDate = new Date();
        String rid = generationTimeId(nowDate);
        vo.setRunnerId(rid);
        vo.setStatus(ATTACK_STATUS_STARTING);
        vo.setStatusLabel(attackRunnerStatusService.getByStatus(ATTACK_STATUS_STARTING));
        DeviceLocation location = deviceLocationService.get();
        Object config = null;
        if (WORKING_MODE_1.equals(workingMode)) {
            SpotBeamConfVO spotBeamConfVO = spotBeamConfService.getSpotBeamConf();
            if (Objects.nonNull(spotBeamConfVO)) {
                vo.setSatelliteId(spotBeamConfVO.getSatelliteId());
                vo.setSatelliteName(spotBeamConfVO.getSatelliteName());
                Runner1Config runnerConfig = new Runner1Config();
                runnerConfig.setGlobalFreq(spotBeamConfVO.getGlobalFreq());
                runnerConfig.setSateLocation(spotBeamConfVO.getSateLocation());
                runnerConfig.setSatelliteId(spotBeamConfVO.getSatelliteId());
                runnerConfig.setLongitude(spotBeamConfVO.getLongitude());
                runnerConfig.setLatitude(spotBeamConfVO.getLatitude());
                runnerConfig.setAltitude(spotBeamConfVO.getAltitude());
                config = runnerConfig;
            }
        }
        if (WORKING_MODE_2.equals(workingMode)) {
            Runner2Config runnerConfig = new Runner2Config();
            BeanUtils.copyProperties(dto, runnerConfig);
            vo.setSatelliteId(dto.getSatelliteId());
            vo.setSatelliteName(satelliteInfoService.getName(dto.getSatelliteId()));
//            runnerConfig.setAdsorptionUser(safetyParamConfigService.getAdsorptionUser());
            config = runnerConfig;
        }
        if (WORKING_MODE_3.equals(workingMode)) {
            vo.setSatelliteId(dto.getSatelliteId());
            vo.setSatelliteName(satelliteInfoService.getName(dto.getSatelliteId()));
            SatelliteVO satelliteVO = satelliteService.getBySid(dto.getSatelliteId());
            if (Objects.nonNull(satelliteVO)) {
                Runner3Config runnerConfig = new Runner3Config();
                runnerConfig.setGlobalFreq(satelliteVO.getGlobalFreq());
                runnerConfig.setSateLocation(satelliteVO.getLongitude());
                runnerConfig.setSatelliteId(satelliteVO.getSatelliteId());
                config = runnerConfig;
            }
        }
        AttackRunner runner = new AttackRunner();
        BeanUtils.copyProperties(vo, runner);
        runner.setWorkingMode(workingMode);
        runner.setLongitude(location.getLongitude());
        runner.setLatitude(location.getLatitude());
        runner.setConfig(fastJsonToString(config));
        runner.setStartTime(nowDate);
        mapper.insert(runner);
        attackRunnerCommand(runner, ATTACK_START, true);
        return vo;
    }


    @Override
    public AttackRunnerVO updateRunner(AttackRunnerDTO dto) {
        AttackRunner runner = getByRid(dto.getRunnerId());
        if (Objects.isNull(runner)){
            runner = new AttackRunner();
            runner.setRunnerId(dto.getRunnerId());
            attackRunnerCommand(runner, ATTACK_STOP, false);
            return null;
        }
        runner.setStatus(ATTACK_STATUS_STOPPING);
        attackRunnerCommand(runner, ATTACK_STOP, true);
        runner.setEndTime(new Date());
        mapper.updateById(runner);
        return convertVO(runner);
    }

    @Override
    public AttackRunner getByRid(String rid) {
        if (StringUtils.isNull(rid)) return null;
        LambdaQueryWrapper<AttackRunner> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AttackRunner::getRunnerId, rid);
        return mapper.selectOne(wrapper);
    }

    /**
     * 是否有计时器
     * @return
     */
    @Override
    public Boolean isRunnerScheduledFuture() {
        return Objects.nonNull(runnerScheduledFuture);
    }


    /**
     * 发送启动、停止指令
     *
     * @param runner
     * @param start（1：启动                        0：停止）
     * @param isTiming（是否启动计时器界面操作需要，Java主动不需要）
     */
    public void attackRunnerCommand(AttackRunner runner, Integer start, Boolean isTiming) {
        if (Objects.isNull(runner)) return;
        AttackMode attackMode = new AttackMode();
        attackMode.setAttackRunnerId(runner.getRunnerId());
        attackMode.setStart(start);
        attackMode.setAttackRunnerType(runner.getWorkingMode());
        JSONObject object = stringToFastJson(runner.getConfig());
        if (object != null) attackMode.setConfig(object);
        producerService.commandAttackMode(attackMode);
        //先清除计时器，没有就不清
        //避免有重复的计时器产生
        cancelTimeoutHandle();
        //创建计时器，增加超时处理
        if (isTiming) runnerTimeoutHandle(runner.getRunnerId(), start, runner.getWorkingMode());
    }

    /**
     * 为了处理模式启动停止请求超时的后续操作
     *
     * @param rid
     * @param status
     */
    public void runnerTimeoutHandle(String rid, Integer status,Integer workingMode) {
        if (Objects.isNull(rid) || Objects.isNull(status) || Objects.isNull(workingMode)) {
            logger.error("runnerTimeoutHandle必要参数缺失runnerId：{}，status：{}，workingMode：{}",rid,status,workingMode);
            return;
        }
        // 创建一个单线程的调度程序
        ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
        logger.info("发送行动模式{}指令{}启动计时器", rid, status);
        // 使用 schedule 方法延迟60秒执行任务
        ScheduledFuture<?> schedule = scheduler.schedule(() -> {
            logger.info("计时器内的超时验证，需要关闭攻击模式rid：{}", rid);
            stopAttackRunner(rid, ERROR_MSG, "启动超时，请检查装填模块！");
            runnerScheduledFuture = null;
        }, 60, TimeUnit.SECONDS);
        RunnerScheduledFuture future = new RunnerScheduledFuture();
        future.setRunnerId(rid);
        future.setStatus(status);
        future.setWorkingMode(workingMode);
        future.setScheduledFuture(schedule);
        runnerScheduledFuture = future;
        // 关闭调度程序，避免额外的资源占用
        scheduler.shutdown();
    }

    /**
     * 启动模式时需要做的处理
     *
     * @param runner
     */
    public void startAttackRunner(AttackRunner runner) {
        if (Objects.isNull(runner)) return;
        runner.setStatus(ATTACK_STATUS_RUNNING);
        mapper.updateById(runner);
        logger.info("模式启动成功：{}", runner.getRunnerId());
        taskService.getTaskExecute(runner.getWorkingMode());
        sendStringMessageAll(sendJsonToString(ATTACK_RUNNER, convertVO(runner), "success", "模式启动成功"), false);
    }

    /**
     * 关闭模式时需要做的处理
     *
     * @param rid
     */
    public void stopAttackRunner(String rid, String level, String msg) {
        if (Objects.isNull(rid)) return;
        AttackRunner runner = getByRid(rid);
        if (Objects.isNull(runner)) {
            logger.info("攻击模式不存在");
            return;
        }
        runner.setStatus(ATTACK_STATUS_STOP);
        runner.setEndTime(new Date());
        mapper.updateById(runner);
        //清除评估行动列表
        taskService.deleteTaskExecute();
        //清除吸附用户列表
        adsorbUserService.deleteAdsorbUser();
        //清除攻击信令列表
        txSignalDataService.deleteList();
        //Ⅱ、Ⅲ型需要重新下发全球波束频点，波束控制
        initSpotBeamConf();
        //WS通知前端
        sendStringMessageAll(sendJsonToString(ATTACK_RUNNER, getDefaultRunner(), level, msg), false);
    }

    public void cancelTimeoutHandle() {
        if (Objects.isNull(runnerScheduledFuture) || Objects.isNull(runnerScheduledFuture.getScheduledFuture())) return;
        logger.info("取消模式计时器");
        runnerScheduledFuture.getScheduledFuture().cancel(true);
        runnerScheduledFuture = null;
    }

    /**
     * Ⅱ、Ⅲ型关闭时需要下发全球通道配置和控守波束的配置
     */
    public void initSpotBeamConf() {
        Integer workingMode = getWorkingMode();
        if (Objects.isNull(workingMode)) return;
        if (WORKING_MODE_1.equals(workingMode)) return;
        SpotBeamConfVO conf = spotBeamConfService.getSpotBeamConf();
        ControlChannel channel = new ControlChannel();
        channel.setADChannalNo(0);
        channel.setBeamId(0);
        channel.setBearType(12);
        channel.setChannalNo(0);
        channel.setDaopu(0);
        channel.setFrequency(conf.getGlobalFreq());
        channel.setGain(10);
        channel.setPriority(3);
        producerService.commandControlChannel(channel);
        ControlSpotBeam spotBeam = new ControlSpotBeam();
        spotBeam.setRegionalSpotBeamId(conf.getRegionalSpotBeamId());
        spotBeam.setNarrowSpotBeamId(conf.getNarrowSpotBeamId());
        producerService.commandControlSpotBeam(spotBeam);
    }

    /**
     * //相关逻辑迁移，此处仅记录日志
     *
     * @param jo
     */
    @Override
    public void handleAttackRunner(JSONObject jo,Integer type) {
        logger.info("攻击模式命令响应0xB1:{}", jo);
        String attackRunnerId = jo.getString("attackRunnerId");
        Integer workingMode = jo.getInteger("attackRunnerType");
        KafkaRunnerStatus attackStatus = new KafkaRunnerStatus();
        boolean isRun = false;
        if (ATTACK_RUNNER.equals(type)){
            isRun = true;
            Integer status = jo.getInteger("status");
            Integer success = jo.getInteger("success");
            attackStatus.setStatus(status);
            attackStatus.setAttackRunnerType(workingMode);
            if (ATTACK_START.equals(status) && ATTACK_SUCCESS.equals(success)){
                attackStatus.setAttackRunnerId(attackRunnerId);
            }
            if (ATTACK_STOP.equals(status) && ATTACK_SUCCESS.equals(success)){
                attackStatus.setAttackRunnerId(null);
            }
        }
        if (ATTACK_RUNNER_START.equals(type)){
            isRun = true;
            attackStatus.setAttackRunnerId(attackRunnerId);
            attackStatus.setAttackRunnerType(workingMode);
            attackStatus.setStatus(ATTACK_START);
        }
        if (ATTACK_RUNNER_STOP.equals(type)){
            isRun = true;
            attackStatus.setAttackRunnerId(null);
            attackStatus.setAttackRunnerType(workingMode);
            attackStatus.setStatus(ATTACK_STOP);
        }
        if (!isRun)return;
        redisCache.setCacheObject(RedisConstants.REDIS_KAFKA_ATTACK_STATUS, attackStatus, RedisConstants.REDIS_KAFKA_ATTACK_STATUS_TIMEOUT, TimeUnit.SECONDS);
        isAttackRunner();
    }

    public void isAttackRunner(){
        KafkaRunnerStatus attackStatus = this.getKafkaRunnerStatus();
        AttackRunner rRunner = getByRid(attackStatus.getAttackRunnerId());
        //存在计时器
        if (Objects.nonNull(runnerScheduledFuture)) {
            //计时器模式启动
            //计时器内模式ID与上报的一致那么启动成功
            if (runnerScheduledFuture.getRunnerId().equals(attackStatus.getAttackRunnerId()) && ATTACK_START.equals(runnerScheduledFuture.getStatus())){
                startAttackRunner(rRunner);
                cancelTimeoutHandle();
                return;
            }
            if (Objects.isNull(attackStatus.getAttackRunnerId()) && ATTACK_STOP.equals(runnerScheduledFuture.getStatus())){
                AttackRunner runner = new AttackRunner();
                runner.setRunnerId(runnerScheduledFuture.getRunnerId());
                runner.setWorkingMode(runnerScheduledFuture.getWorkingMode());
                attackRunnerCommand(runner, ATTACK_STOP, false);
                stopAttackRunner(runner.getRunnerId(),SUCCESS_MSG, "模式停止成功");
                logger.info("模式停止成功：{}", runner.getRunnerId());
                cancelTimeoutHandle();
            }
        }
    }

    public AttackRunnerVO getDefaultRunner() {
        AttackRunnerVO vo = new AttackRunnerVO();
        SpotBeamConfVO spotBeamConfVO = spotBeamConfService.getSpotBeamConf();
        if (Objects.isNull(spotBeamConfVO)) return null;
        vo.setSatelliteId(spotBeamConfVO.getSatelliteId());
        vo.setSatelliteName(spotBeamConfVO.getSatelliteName());
        vo.setGlobalFreq(spotBeamConfVO.getGlobalFreq());
        vo.setSateLocation(spotBeamConfVO.getSateLocation());
        vo.setStatus(ATTACK_STATUS_PENDING);
        vo.setStatusLabel(attackRunnerStatusService.getByStatus(ATTACK_STATUS_PENDING));
        return vo;
    }

    public AttackRunnerVO convertVO(AttackRunner runner) {
        if (Objects.isNull(runner)) return null;
        AttackRunnerVO vo = new AttackRunnerVO();
        BeanUtils.copyProperties(runner, vo);
        vo.setSatelliteName(satelliteInfoService.getName(runner.getSatelliteId()));
        Integer status = runner.getStatus();
        vo.setStatusLabel(attackRunnerStatusService.getByStatus(status));
        if (ATTACK_STATUS_RUNNING.equals(status)) vo.setRunningTime(getRunnerTime(runner.getStartTime()));
        return vo;
    }

    @Override
    public void verifyAttackStatus(String strData) {
        //TODO:需要打开
//        logger.info("Kafka上报装填发射模块内状态：{}时间：{}", strData, new Date());
        KafkaRunnerStatus attackStatus = jsonStrToClass(strData, KafkaRunnerStatus.class);
        if (StringUtils.isNull(attackStatus)) return;
        //模式没有运行就不需要保留runnerId
        attackStatus.setAttackRunnerId(KafkaConstants.TASK_START.equals(attackStatus.getStatus()) ? attackStatus.getAttackRunnerId() : null);
        redisCache.setCacheObject(RedisConstants.REDIS_KAFKA_ATTACK_STATUS, attackStatus, RedisConstants.REDIS_KAFKA_ATTACK_STATUS_TIMEOUT, TimeUnit.SECONDS);
    }

    public void verifyRunnerStatus() {
        //获取库内非停止模式状态(启动中、运行中、停止中)
        AttackRunner mRunner = get();
        //获取Redis内存储的攻击相关的状态
        KafkaRunnerStatus attackStatus = this.getKafkaRunnerStatus();
        //装填模块没有上报心跳且没有模式定时任务同时库内也不存在非停止模式状态那么不处理
        if (Objects.isNull(attackStatus) && Objects.isNull(runnerScheduledFuture) && Objects.isNull(mRunner)) return;

        //装填模块超时处理
        if (Objects.isNull(attackStatus)) {
            //存在定时任务
            //关闭定时任务返回装填超时
            if (Objects.nonNull(runnerScheduledFuture)){
                String runnerId = runnerScheduledFuture.getRunnerId();
                stopAttackRunner(runnerId, ERROR_MSG, "装填模块超时，请检查装填模块");
                logger.error("装填模块超时,清除存在定时任务,rid:{},start:{}", runnerId, runnerScheduledFuture.getStatus());
                cancelTimeoutHandle();
                return;
            }
            //存在非停止模式状态
            stopAttackRunner(mRunner.getRunnerId(),ERROR_MSG, "装填模块超时，关闭模式");
            logger.error("装填模块超时,处理非停止模式状态，rid:{}", mRunner.getRunnerId());
            return;
        }

        //装填模块运行中
        //根据上报的模式ID获取库内的状态
        AttackRunner rRunner = getByRid(attackStatus.getAttackRunnerId());
        if (Objects.nonNull(attackStatus.getAttackRunnerId())) {
            //如果库内不存在就发送关闭指令
            //不需要上报到界面上
            if (Objects.isNull(rRunner)){
                AttackRunner runner = new AttackRunner();
                runner.setRunnerId(attackStatus.getAttackRunnerId());
                runner.setWorkingMode(attackStatus.getAttackRunnerType());
                attackRunnerCommand(runner, ATTACK_STOP, false);
                logger.error("装填模块存在模式运行但是库内不存在，主动发送停止,attackStatus:{}", attackStatus);
                return;
            }
            //与库内保留的数据不一致时
            //装填模块运行，库内不运行
            //下发停止指令
            if (Objects.isNull(mRunner)){
                AttackRunner runner = new AttackRunner();
                runner.setRunnerId(attackStatus.getAttackRunnerId());
                runner.setWorkingMode(attackStatus.getAttackRunnerType());
                attackRunnerCommand(runner, ATTACK_STOP, false);
                logger.error("装填模块运行，库内不运行,attackStatus:{}", attackStatus);
                return;
            }
            //装填模块运行，库内也运行，但是运行的Id与库内的不一致
            //处理库内的脏数据
            //下发停止指令
            if (!attackStatus.getAttackRunnerId().equals(mRunner.getRunnerId())){
                AttackRunner runner = new AttackRunner();
                runner.setRunnerId(attackStatus.getAttackRunnerId());
                runner.setWorkingMode(attackStatus.getAttackRunnerType());
                attackRunnerCommand(runner, ATTACK_STOP, false);
                stopAttackRunner(mRunner.getRunnerId(),ERROR_MSG, "运行模式与装填模块保留数据不一致，关闭模式");
                logger.error("运行模式与装填模块保留数据不一致，关闭模式,attackStatus:{},mRunner:{}", attackStatus,mRunner);
                return;
            }
        }

        //装填停了，库内的并没有停
        if (Objects.nonNull(mRunner) && Objects.isNull(rRunner) && Objects.isNull(runnerScheduledFuture)){
            stopAttackRunner(mRunner.getRunnerId(),null, null);
            logger.error("装填停了，库内的并没有停,mRunner:{},attackStatus:{}", mRunner, attackStatus);
            return;
        }
        isAttackRunner();
    }

    public Long getRunnerTime(Date st) {
        if (StringUtils.isNull(st)) return null;
        return new Date().getTime() - st.getTime();
    }


    /**
     * 检测状态是否运行
     *
     * @param workingMode 需要切换的模式
     * @return
     */
    public Boolean checkRunningStatus(Integer workingMode) {

        AttackRunner attackRunnerLast = baseMapper.getAttackRunnerLast();

        if (Objects.isNull(attackRunnerLast)) {
            return true;
        }
        if (attackRunnerLast.getWorkingMode() != workingMode && (attackRunnerLast.getStatus() == 1 || attackRunnerLast.getStatus() == 2)) {
            return false;
        }
        return true;
    }

}
