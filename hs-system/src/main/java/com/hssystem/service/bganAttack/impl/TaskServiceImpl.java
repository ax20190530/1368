package com.hssystem.service.bganAttack.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hssystem.common.constant.DataSourceConstants;
import com.hssystem.common.constant.KafkaConstants;
import com.deepoove.poi.XWPFTemplate;
import com.deepoove.poi.data.MiniTableRenderData;
import com.deepoove.poi.data.RowRenderData;
import com.deepoove.poi.data.TextRenderData;
import com.hssystem.common.constant.RedisConstants;
import com.hssystem.common.constant.RunnerConstants;
import com.hssystem.common.enums.SatelliteSimulateTaskTypeEnum;
import com.hssystem.common.enums.SimulatTaskTypeEnum;
import com.hssystem.common.enums.TaskStatusEnum;
import com.hssystem.common.kafka.model.*;
import com.hssystem.common.kafka.service.ProducerService;
import com.hssystem.common.redis.RedisCache;
import com.hssystem.dto.bgan.SpotBeamInfoDTO;
import com.hssystem.dto.bganAttack.AttackRunnerDTO;
import com.hssystem.dto.bganAttack.PageTaskDTO;
import com.hssystem.dto.bganAttack.SaveOrEditTaskDTO;
import com.hssystem.dto.bganAttack.TaskDTO;
import com.hssystem.model.bgan.DeviceLocation;
import com.hssystem.model.bgan.SpotBeamInfo;
import com.hssystem.model.bganAttack.*;
import com.hssystem.mapper.bganAttack.TaskMapper;
import com.hssystem.dto.bganAttack.PageTaskDTO;
import com.hssystem.dto.bganAttack.SaveOrEditTaskDTO;
import com.hssystem.model.bgan.DeviceLocation;
import com.hssystem.model.bganAttack.AttackRunner;
import com.hssystem.model.bganAttack.Task;
import com.hssystem.mapper.bganAttack.TaskMapper;
import com.hssystem.model.bganAttack.TaskProcessEval;
import com.hssystem.model.bganAttack.TxSignalData;
import com.hssystem.model.sysUser.SafetyParamConfig;
import com.hssystem.service.bgan.DeviceLocationService;
import com.hssystem.service.bgan.SatelliteService;
import com.hssystem.service.bgan.SignalDataService;
import com.hssystem.service.bgan.SpotBeamConfService;
import com.hssystem.service.bgan.impl.SpotBeamInfoServiceImpl;
import com.hssystem.service.bganAttack.AttackRunnerService;
import com.hssystem.service.bganAttack.TaskProcessEvalService;
import com.hssystem.service.bganAttack.TaskService;
import com.hssystem.service.bganAttack.TaskStatusService;
import com.hssystem.service.bganAttack.*;
import com.hssystem.service.sysUser.SafetyParamConfigService;
import com.hssystem.service.sysUser.SysConfigService;
import com.hssystem.service.sysUser.SysFpgaChannelConfigService;
import com.hssystem.service.sysUser.impl.SafetyParamConfigServiceImpl;
import com.hssystem.service.system.DevOpsService;
import com.hssystem.utils.BeanUtils;
import com.hssystem.utils.StringUtils;
import com.hssystem.vo.bgan.SpotBeamConfVO;
import com.hssystem.vo.bganAttack.*;
import com.hssystem.vo.sysUser.UserVO;
import com.hssystem.vo.system.BasicConfigVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import javax.servlet.http.HttpServletResponse;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.*;
import java.util.stream.Stream;

import static com.hssystem.common.constant.ConfigKeyConstants.*;
import static com.hssystem.common.constant.EvalConstants.EVAL_ESTIMATE;
import static com.hssystem.common.constant.EvalConstants.EVAL_TRANSMIT;
import static com.hssystem.common.constant.KafkaConstants.*;
import static com.hssystem.common.constant.LoggerConstants.SYS_USER;
import static com.hssystem.common.constant.MsgConstants.ERROR_MSG;
import static com.hssystem.common.constant.RedisConstants.*;
import static com.hssystem.common.constant.RunnerConstants.*;
import static com.hssystem.common.constant.TaskConstants.*;
import static com.hssystem.common.constant.TaskProcessEvalConstants.*;
import static com.hssystem.common.ws.WsServerEndpoint.sendJsonToString;
import static com.hssystem.common.ws.WsServerEndpoint.sendStringMessageAll;
import static com.hssystem.utils.CommonUtils.generationSmsSendTime;
import static com.hssystem.utils.CommonUtils.generationTimeId;
import static com.hssystem.utils.ConvertUtils.hexToInteger;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author xxxx
 * @since 2024-03-25
 */
@Service
@Slf4j
public class TaskServiceImpl extends ServiceImpl<TaskMapper, Task> implements TaskService {

    Logger logger = LoggerFactory.getLogger(SYS_USER);

    @Resource
    TaskMapper mapper;
    @Resource
    RedisCache redisCache;
    @Resource
    ProducerService producerService;
    @Resource
    SpotBeamConfService spotBeamConfService;
    @Resource
    AttackRunnerService attackRunnerService;
    @Resource
    TaskProcessEvalService taskProcessEvalService;
    @Resource
    TaskStatusService taskStatusService;
    @Resource
    DevOpsService devOpsService;
    @Resource
    SatelliteService satelliteService;
    @Resource
    private TaskWaveService taskWareService;

    @Resource
    private SafetyParamConfigService safetyParamConfigService;

    @Resource
    private SysConfigService sysConfigService;

    @Resource
    DeviceLocationService deviceLocationService;

    @Resource
    SignalDataService signalDataService;

    @Resource
    TxSignalDataService txSignalDataService;

    @Resource
    TaskProcessEvalService evalService;

    @Resource
    SafetyParamConfigServiceImpl safetyParamConfigServiceImpl;

    @Resource
    AttackChannelService attackChannelService;

    @Resource
    private SysFpgaChannelConfigService sysFpgaChannelConfigService;

    Map<String, ScheduledFuture<?>> scheduledFutures = new HashMap<>();

    List<TaskScheduledFuture> taskScheduledFutures = new ArrayList<>();

    List<CommandInstructTask> commandInstructTaskList = new ArrayList<>();

    /**
     * 终端/卫星下发任务
     *
     * @param saveDTO
     */
    @Override
    @DS(DataSourceConstants.BGAN_ATTACK)
    public void satelliteIssueTask(SaveOrEditTaskDTO saveDTO) {
        try {
            Task task = null;
            task = this.getTaskByTaskId(saveDTO.getTaskId());
            if (Objects.isNull(task)) {
                task = new Task();
                task.setStatus(TaskStatusEnum.START_EXECUTE.getKey());
                task.setExecTime(new Date());
                String trainingMode = redisCache.getCacheObject(RedisConstants.TRAINING_MODE);
                task.setTrainingMode(Integer.valueOf(trainingMode));

                // 赋值imsi相应的值
                if (StringUtils.isNotEmpty(task.getImsi())) {
                    SafetyParamConfig config = safetyParamConfigService.getByImsi(task.getImsi());
                    if (Objects.nonNull(config)) {
                        task.setKiAes(config.getKiAes());
                        task.setOpcAes(config.getOpcAes());
                    }
                }

                if (saveDTO.getWorkingMode() == 1) return;
                else if (saveDTO.getWorkingMode() == 2) {
                    task.setAccount("UE");
                    task.setOwner("UE");
                    DeviceLocation location = deviceLocationService.get();
                    task.setSLongitude(location.getLongitude());
                    task.setSLatitude(location.getLatitude());
                    task.setSAltitude(location.getAltitude());
                    task.setMLongitude(location.getLongitude());
                    task.setMLatitude(location.getLatitude());
                    task.setCallDirection(1);

                    String value = sysConfigService.getValue(WORKING_MODE_2_CONFIG);
                    if (StringUtils.isNotEmpty(value)) {
                        Runner2Config runner2Config = JSONObject.parseObject(value, Runner2Config.class);
                        if (Objects.nonNull(runner2Config.getSatelliteId()))
                            task.setSatelliteId(runner2Config.getSatelliteId());
                        if (Objects.nonNull(runner2Config.getRegionalSpotBeamId()))
                            task.setSpotBeamId(runner2Config.getRegionalSpotBeamId());
                    }
                } else {
                    task.setAccount("satellite");
                    task.setOwner("satellite");
                    DeviceLocation location = deviceLocationService.get();
                    task.setSLongitude(location.getLongitude());
                    task.setSLatitude(location.getLatitude());
                    task.setSAltitude(location.getAltitude());
                    task.setMLongitude(location.getLongitude());
                    task.setMLatitude(location.getLatitude());
                    task.setCallDirection(0);
                }
            }
            BeanUtils.copNotNullField(saveDTO, task);

            this.saveOrUpdate(task);
        } catch (Exception e) {
            log.error(e.getMessage());
        }
    }

    @Override
    public void saveTaskVO(SaveOrEditTaskDTO saveDTO) {
        try {
            logger.info("处理下发武器任务，saveTaskVO:{}", saveDTO);
            Task taskByTaskId = this.getTaskByTaskId(saveDTO.getTaskId());
            if (Objects.nonNull(taskByTaskId)) {
                return;
            }
            Task task = new Task();
            BeanUtils.copyProperties(saveDTO, task);
            // 赋值实际经纬度
            if (WORKING_MODE_3.equals(task.getWorkingMode()) && (Objects.isNull(task.getSLongitude()) || Objects.isNull(task.getSLatitude()) || Objects.isNull(task.getSAltitude()))) {
                DeviceLocation location = deviceLocationService.get();
                task.setSLongitude(location.getLongitude());
                task.setSLatitude(location.getLatitude());
                task.setSAltitude(location.getAltitude());
            }
            Integer channelNo = attackChannelService.getChannelNo();
            if (Objects.isNull(channelNo)) return;
            this.editAndCheckTask(task, channelNo);
            // 保存波次
            if (Objects.nonNull(saveDTO.getTaskWaveList())) {
                taskWareService.saveBatch(saveDTO.getTaskWaveList());
            }
            producerService.sendMessageByTop(KafkaConstants.FEED_BACK_WEAPON_TASK_STATUS, JSONObject.toJSONString(task));
            logger.info("处理下发武器任务完成反馈，task:{}", task);
        } catch (Exception e) {
            log.error(e.getMessage());
        }
    }

    @Override
    public TaskVO saveOrEditTask(UserVO userVO, SaveOrEditTaskDTO dto) {
        if (StringUtils.isNull(dto)) return null;
        Task task = new Task();
        if (Objects.equals(dto.getWorkingMode(), WORKING_MODE_1)){
            attackChannelService.isCheckChannel(dto);
            Date date = new Date();
            if (StringUtils.isNotEmpty(dto.getTaskId())) {
                task = getTaskByTaskId(dto.getTaskId());
                BeanUtils.copyProperties(dto, task);
            } else {
                BeanUtils.copyProperties(dto, task);
                task.setTaskId(generationTimeId(date));
                task.setAccount(userVO.getAccount());
                task.setOwner(userVO.getUserName());
            }
        }else {
            if (StringUtils.isNotEmpty(dto.getTaskId())) {
                task = getTaskByTaskId(dto.getTaskId());
                BeanUtils.copyProperties(dto, task);
            } else {
                BeanUtils.copyProperties(dto, task);
                task.setTaskId(generationTimeId(new Date()));
                task.setAccount(userVO.getAccount());
                task.setOwner(userVO.getUserName());
                if (!WORKING_MODE_4.equals(task.getWorkingMode())) {
                    BasicConfigVO basicConfig = devOpsService.getBasicConfig();
                    if (StringUtils.isNotNull(basicConfig.getWorkingMode()))
                        task.setWorkingMode(basicConfig.getWorkingMode());
                }
            }
        }
        return this.editAndCheckTask(task, dto.getChannelNo());
    }

    public TaskVO editAndCheckTask(Task task, Integer channelNo) {
        if (StringUtils.isNotEmpty(task.getImsi())) {
            SafetyParamConfig config = safetyParamConfigService.getByImsi(task.getImsi());
            if (Objects.nonNull(config)) {
                task.setKiAes(config.getKiAes());
                task.setOpcAes(config.getOpcAes());
            }
        } else {
            task.setKiAes(null);
            task.setOpcAes(null);
        }
        String sid = sysConfigService.getValue(SID);
        if (StringUtils.isNotEmpty(sid)) task.setSid(Integer.valueOf(sid));
        Task oTask = getTaskByTaskId(task.getTaskId());
        if (StringUtils.isNotNull(oTask)) task.setWorkingMode(oTask.getWorkingMode());

        if (task.getTrainingMode() == null) {
            String trainingMode = redisCache.getCacheObject(RedisConstants.TRAINING_MODE);
            task.setTrainingMode(Integer.valueOf(trainingMode));
        }

        if (WORKING_MODE_1.equals(task.getWorkingMode()) || WORKING_MODE_4.equals(task.getWorkingMode())) {
            SpotBeamConfVO spotBeamConfVO = spotBeamConfService.getSpotBeamConf();
            task.setSLongitude(spotBeamConfVO.getLongitude());
            task.setSLatitude(spotBeamConfVO.getLatitude());
            task.setSAltitude(spotBeamConfVO.getAltitude());
            task.setSatelliteId(spotBeamConfVO.getSatelliteId());
            task.setMLongitude(spotBeamConfVO.getLongitude());
            task.setMLatitude(spotBeamConfVO.getLatitude());
            task.setCallDirection(1);
        } else if (WORKING_MODE_2.equals(task.getWorkingMode())) {
            DeviceLocation location = deviceLocationService.get();
            task.setSLongitude(location.getLongitude());
            task.setSLatitude(location.getLatitude());
            task.setSAltitude(location.getAltitude());
            task.setMLongitude(location.getLongitude());
            task.setMLatitude(location.getLatitude());
            AttackRunnerVO runner = attackRunnerService.getVO();
            task.setRunnerId(runner.getRunnerId());
            task.setSatelliteId(runner.getSatelliteId());
            task.setCallDirection(0);
        } else if (WORKING_MODE_3.equals(task.getWorkingMode())) {
            task.setCallDirection(1);
        }
        Boolean checked = checkTaskStatus(task);
        if (checked) task.setStatus(TaskStatusEnum.WAIT_EXECUTE.getKey());
        else task.setStatus(TaskStatusEnum.WAIT_FILLING.getKey());
        if (TASK_TYPE_ID_1.equals(task.getTaskTypeId()) && checked) {
            task.setStatus(TaskStatusEnum.START_EXECUTE.getKey());
            task.setExecTime(new Date());
        }
        TaskVO vo = saveOrUpdateTask(task);

        handleTaskExecute(vo);

        if (TASK_TYPE_ID_1.equals(task.getTaskTypeId()) && checked) {
            try {
//                sysFpgaChannelConfigService.managerChannel(task.getLDownFreq(),task.getSpotBeamId());
                attackChannelService.updateByChannelNo(new AttackChannel(channelNo, task.getTaskId()));
            }catch (Exception e){
                e.printStackTrace();
            }
        }
        return vo;
    }


    @Override
    public TaskVO executeTask(SaveOrEditTaskDTO dto) {
        Task task = getTaskByTaskId(dto.getTaskId());
        if (WORKING_MODE_1.equals(task.getWorkingMode())) {
            task.setStatus(TaskStatusEnum.START_EXECUTE_IN.getKey());
            task.setTaskTypeId(dto.getTaskTypeId());
            AttackRunnerVO runner = attackRunnerService.getVO();

            AttackRunnerDTO dto2 = new AttackRunnerDTO();
            if (runner.getRunnerId() == null) {
                removeAllCommandInstructTask();
                AttackRunnerVO attackRunnerVO = attackRunnerService.saveRunner(dto2);
                runner.setRunnerId(attackRunnerVO.getRunnerId());
            }

            task.setRunnerId(runner.getRunnerId());
            addCommandInstructTask(new CommandInstructTask(TASK_START, task.getTaskId(), task, true));

            DeviceLocation location = deviceLocationService.get();
            if (Objects.nonNull(location)) {
                task.setSLongitude(location.getLongitude());
                task.setSLatitude(location.getLatitude());
                task.setSAltitude(location.getAltitude());
            }

            TaskVO vo = saveOrUpdateTask(task);
            attackChannelService.sendChannel();
            evalService.estimateTaskProcessEval(vo.getTaskId(), null, null, 256);
            producerService.sendMessageByTop(KafkaConstants.FEED_BACK_WEAPON_TASK_STATUS, JSONObject.toJSONString(task));
            return vo;
        } else {
            if (TASK_TYPE_ID_14.equals(task.getTaskTypeId())) {
                task.setStatus(TaskStatusEnum.START_EXECUTE.getKey());
                AttackRunner runner = attackRunnerService.getRec();
                task.setRunnerId(runner.getRunnerId());
                txSignalDataService.saveBatchData(signalDataService.getSignalByImsi(task.getImsi()), task.getTaskId());
            } else {
                task.setStatus(TaskStatusEnum.START_EXECUTE_IN.getKey());
                AttackRunnerVO runner = attackRunnerService.getVO();
                task.setRunnerId(runner.getRunnerId());
                if (WORKING_MODE_2.equals(task.getWorkingMode())) task.setSatelliteId(runner.getSatelliteId());
                //TODO:在线干扰、待机干扰需要主动给安全参数，并且要添加吸附信息
                if (TASK_TYPE_ID_15.equals(task.getTaskTypeId()) || TASK_TYPE_ID_16.equals(task.getTaskTypeId())) {
                    SimulateUserParam simulateUserParam = new SimulateUserParam();
                    simulateUserParam.setImsi(task.getImsi());
                    safetyParamConfigServiceImpl.handleSafetyParam(simulateUserParam);
                }
                taskCommand(task, TASK_START, true);
            }

            DeviceLocation location = deviceLocationService.get();
            if (Objects.nonNull(location)) {
                task.setSLongitude(location.getLongitude());
                task.setSLatitude(location.getLatitude());
                task.setSAltitude(location.getAltitude());
            }

            task.setExecTime(new Date());

            TaskVO vo = saveOrUpdateTask(task);
            handleTaskExecute(vo);
            producerService.sendMessageByTop(KafkaConstants.FEED_BACK_WEAPON_TASK_STATUS, JSONObject.toJSONString(task));
            return vo;
        }
    }

    @Override
    public void changeStatus(String taskId, Integer status) {
        Task oTask = getTaskByTaskId(taskId);
        oTask.setStatus(status);
        producerService.sendMessageByTop(KafkaConstants.FEED_BACK_WEAPON_TASK_STATUS, JSONObject.toJSONString(oTask));
    }

    @Override
    public TaskVO cancelTask(SaveOrEditTaskDTO dto) {
        Task task = getTaskByTaskId(dto.getTaskId());
        task.setStatus(TaskStatusEnum.CALL_OFF.getKey());
        TaskVO vo = saveOrUpdateTask(task);
        handleTaskExecute(vo);
        producerService.sendMessageByTop(KafkaConstants.FEED_BACK_WEAPON_TASK_STATUS, JSONObject.toJSONString(task));
        return vo;
    }


    /**
     * 启动行动时要做的操作
     *
     * @param task
     */
    public void startTask(Task task) {
        if (Objects.isNull(task)) return;
        task.setStatus(TaskStatusEnum.START_EXECUTE.getKey());
        this.updateTaskStatusAndSend(task);
        //保留5分钟之内的信令
//        if (WORKING_MODE_1.equals(task.getWorkingMode())) txSignalDataService.saveBatchData(signalDataService.getSignalByImsi(task.getImsi()), task.getTaskId());
        sendStringMessageAll(sendJsonToString(ATTACK_TASK_1_STATUS, convertVO(task), null, null), false);
    }

    /**
     * 关闭行动时要做的操作
     *
     * @param tid
     * @param level
     * @param msg
     */
    public void stopTask(String tid, String level, String msg) {
        if (Objects.isNull(tid)) return;
        Task task = getTaskByTaskId(tid);
        if (Objects.isNull(task)) {
            logger.info("行动不存在");
            return;
        }
        task.setStatus(TaskStatusEnum.EXECUTE_FAIL.getKey());
        task.setFinishTime(new Date());
        TaskStatisticalInfoVO info = this.getTaskStatisticalInfo(task.getTaskId());
        if (Objects.nonNull(info)) task.setResult(info.getResult() ? EXECUTE_SUCCEED : EXECUTE_FAIL);
        TaskVO vo = saveOrUpdateTask(task);
//        handleTaskExecute(vo);
        evalService.estimateTaskProcessEval(vo.getTaskId(), null, null, 255);
        producerService.sendMessageByTop(KafkaConstants.FEED_BACK_WEAPON_TASK_STATUS, JSONObject.toJSONString(task));
    }

    /**
     * 执行完成
     *
     * @param dto
     * @return
     */
    @Override
    public TaskVO restTask(SaveOrEditTaskDTO dto) {
        TaskVO vo = switchReconnaissance(dto.getTaskId());
        attackChannelService.sendChannel();
        return vo;
    }

    /**
     * 执行完成
     *
     * @param dto
     * @return
     */
    @Override
    public TaskVO suspendTask(SaveOrEditTaskDTO dto) {
        Task task = getTaskByTaskId(dto.getTaskId());
        // TODO I型
        if (WORKING_MODE_1.equals(task.getWorkingMode())) {
            if (TASK_TYPE_ID_1.equals(task.getTaskTypeId())) {
                task.setStatus(TaskStatusEnum.EXECUTE_FAIL.getKey());
                task.setFinishTime(new Date());
                TaskStatisticalInfoVO info = this.getTaskStatisticalInfo(task.getTaskId());
                if (Objects.nonNull(info)) task.setResult(info.getResult() ? EXECUTE_SUCCEED : EXECUTE_FAIL);
            } else {
                task.setStatus(TaskStatusEnum.SUSPEND_EXECUTE_IN.getKey());
                task.setFinishTime(new Date());
                addCommandInstructTask(new CommandInstructTask(TASK_STOP, task.getTaskId(), task, true));
            }

            TaskVO vo = saveOrUpdateTask(task);
            attackChannelService.sendChannel();
            evalService.estimateTaskProcessEval(vo.getTaskId(), null, null, 255);
            producerService.sendMessageByTop(KafkaConstants.FEED_BACK_WEAPON_TASK_STATUS, JSONObject.toJSONString(task));
            return vo;
        } else {
            if (TASK_TYPE_ID_14.equals(task.getTaskTypeId())) {
                task.setStatus(TaskStatusEnum.SUSPEND_EXECUTE.getKey());
                task.setFinishTime(new Date());
                TaskStatisticalInfoVO info = this.getTaskStatisticalInfo(task.getTaskId());
                if (Objects.nonNull(info)) task.setResult(info.getResult() ? EXECUTE_SUCCEED : EXECUTE_FAIL);
            } else {
                task.setStatus(TaskStatusEnum.SUSPEND_EXECUTE_IN.getKey());
                task.setFinishTime(new Date());
                taskCommand(task, TASK_STOP, true);
            }

            TaskVO vo = saveOrUpdateTask(task);
            handleTaskExecute(vo);
            evalService.estimateTaskProcessEval(vo.getTaskId(), null, null, 255);
            producerService.sendMessageByTop(KafkaConstants.FEED_BACK_WEAPON_TASK_STATUS, JSONObject.toJSONString(task));
            return vo;
        }
    }

    /**
     * 开始执行中 执行中 终止执行中 变为终止
     *
     * @param workingMode
     */
    @Override
    @DS(DataSourceConstants.BGAN_ATTACK)
    public void suspendAllTask(Integer workingMode) {
        List<Task> list = this.getNoResultTaskList(workingMode);
        if (list.size() == 0) return;
        list.forEach(task -> {
            task.setStatus(TaskStatusEnum.SUSPEND_EXECUTE.getKey());
            task.setFinishTime(new Date());
            TaskStatisticalInfoVO info = this.getTaskStatisticalInfo(task.getTaskId());
            if (Objects.nonNull(info)) task.setResult(info.getResult() ? EXECUTE_SUCCEED : EXECUTE_FAIL);
            evalService.estimateTaskProcessEval(task.getTaskId(), null, null, 255);
        });
        updateBatchById(list);
    }

    /**
     * 模式停止时候获取所有的没有结果的行动列表（开始执行中 执行中 终止执行中）
     *
     * @param workingMode
     * @return
     */
    public List<Task> getNoResultTaskList(Integer workingMode) {
        LambdaQueryWrapper<Task> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Task::getWorkingMode, workingMode);
        wrapper.eq(Task::getStatus, TaskStatusEnum.START_EXECUTE_IN.getKey()).or().eq(Task::getStatus, TaskStatusEnum.START_EXECUTE.getKey()).or().eq(Task::getStatus, TaskStatusEnum.SUSPEND_EXECUTE_IN.getKey());
        return this.baseMapper.selectList(wrapper);
    }

    /*
     * 模式停止时
     * 获取所有的没有结果的行动列表（开始执行中 执行中 终止执行中）
     * 不包括侦察
     * @return
     */
    public List<Task> getNoResultTaskList() {
        BasicConfigVO basicConfig = devOpsService.getBasicConfig();
        LambdaQueryWrapper<Task> wrapper = new LambdaQueryWrapper<>();
        wrapper.ne(Task::getTaskTypeId, TASK_TYPE_ID_1);
        wrapper.eq(Task::getWorkingMode, basicConfig.getWorkingMode());
        wrapper.in(Task::getStatus, Arrays.asList(TaskStatusEnum.START_EXECUTE_IN.getKey(), TaskStatusEnum.START_EXECUTE.getKey(), TaskStatusEnum.SUSPEND_EXECUTE_IN.getKey()));
        return this.baseMapper.selectList(wrapper);
    }

    @Override
    public TaskVO deleteTask(SaveOrEditTaskDTO dto) {
        Task task = getTaskByTaskId(dto.getTaskId());
        task.setDeleteFlag(DELETE_FLAG);
        TaskVO vo = saveOrUpdateTask(task);
        handleTaskExecute(vo);
        return vo;
    }

    @Override
    public TaskVO copyTask(UserVO userVO, SaveOrEditTaskDTO dto) {
        Task task = getTaskByTaskId(dto.getTaskId());
        Date date = new Date();
        task.setId(null);
        task.setRunnerId(null);
        task.setExecTime(null);
        task.setFinishTime(null);
        task.setAccount(userVO.getAccount());
        task.setOwner(userVO.getUserName());
        task.setTaskId(generationTimeId(date));
        task.setResult(null);
        task.setCreateTime(null);
        if (checkTaskStatus(task)) task.setStatus(TaskStatusEnum.WAIT_EXECUTE.getKey());
        else task.setStatus(TaskStatusEnum.WAIT_FILLING.getKey());
        TaskVO vo = saveOrUpdateTask(task);
        handleTaskExecute(vo);
        return vo;
    }

    @Transactional
    @DS(DataSourceConstants.BGAN_ATTACK)
    public TaskVO saveOrUpdateTask(Task task) {
        String sid = sysConfigService.getValue(SID);
        if (StringUtils.isNotEmpty(sid)) task.setSid(Integer.valueOf(sid));
        saveOrUpdate(task);
        return convertVO(task);
    }

    @Override
    public IPage<TaskVO> pageList(PageTaskDTO dto) {
        Page<Task> page = new Page<>(dto.getPageNum(), dto.getPageSize());
        LambdaQueryWrapper<Task> wrapper = new LambdaQueryWrapper<>();
        wrapper.ne(Task::getDeleteFlag, 1);
        wrapper.isNotNull(Task::getStatus);
        wrapper.orderByDesc(Task::getCreateTime);
        wrapper.eq(null != dto.getTrainingMode(), Task::getTrainingMode, dto.getTrainingMode());
        if (dto.getImsi() != null) wrapper.like(Task::getImsi, dto.getImsi());
        if (dto.getTaskId() != null) wrapper.like(Task::getTaskId, dto.getTaskId());
        if (dto.getName() != null && !dto.getName().equals("")) wrapper.like(Task::getName, dto.getName());
        if (dto.getOwner() != null && !dto.getOwner().equals("")) wrapper.like(Task::getOwner, dto.getOwner());
        if (dto.getStartTime() != null && !dto.getStartTime().equals("") && dto.getEndTime() != null && !dto.getEndTime().equals("")) {
            wrapper.ge(Task::getCreateTime, dto.getStartTime());
            wrapper.le(Task::getCreateTime, dto.getEndTime());
        }
        if (dto.getStatus() != null && dto.getStatus().size() == 1) wrapper.eq(Task::getStatus, dto.getStatus().get(0));
        else if (dto.getStatus() != null && dto.getStatus().size() > 1) wrapper.in(Task::getStatus, dto.getStatus());
        if (dto.getTaskTypeId() != null && dto.getTaskTypeId().size() == 1)
            wrapper.eq(Task::getTaskTypeId, dto.getTaskTypeId().get(0));
        else if (dto.getTaskTypeId() != null && dto.getTaskTypeId().size() > 1)
            wrapper.in(Task::getTaskTypeId, dto.getTaskTypeId());
        if (dto.getWorkingMode() != null && dto.getWorkingMode().size() == 1)
            wrapper.eq(Task::getWorkingMode, dto.getWorkingMode().get(0));
        else if (dto.getWorkingMode() != null && dto.getWorkingMode().size() > 1)
            wrapper.in(Task::getWorkingMode, dto.getWorkingMode());
        String trainingMode = redisCache.getCacheObject(RedisConstants.TRAINING_MODE);
        wrapper.eq(Task::getTrainingMode, Integer.valueOf(trainingMode));
        Page<Task> taskPage = mapper.selectPage(page, wrapper);
        List<Task> tasks = taskPage.getRecords();
        List<TaskVO> vos = tasks.stream().map(this::convertVO).collect(Collectors.toList());
        IPage<TaskVO> pageVO = new Page<>(taskPage.getCurrent(), taskPage.getSize(), taskPage.getTotal());
        pageVO.setRecords(vos);
        return pageVO;
    }

    /**
     * * TODO:要改
     * 处理是否锁定
     *
     * @param vo
     */
    public void handleTaskExecute(TaskVO vo) {
        if (Objects.equals(vo.getWorkingMode(),WORKING_MODE_1)){
            return;
        }
        if (TASK_TYPE_ID_14.equals(vo.getTaskTypeId())) {
            if (TaskStatusEnum.WAIT_FILLING.getKey().equals(vo.getStatus()) || TaskStatusEnum.CALL_OFF.getKey().equals(vo.getStatus()) || DELETE_FLAG.equals(vo.getDeleteFlag())) {
                List<TaskVO> vos = redisCache.getCacheList(TASK_REC_EXECUTE_LIST);
                vos = vos.stream().filter(t -> !t.getTaskId().equals(vo.getTaskId())).collect(Collectors.toList());
                redisCache.deleteObject(TASK_REC_EXECUTE_LIST);
                if (vos.size() > 0) redisCache.setCacheList(TASK_REC_EXECUTE_LIST, vos);
                return;
            }
            if (TaskStatusEnum.WAIT_EXECUTE.getKey().equals(vo.getStatus())) {
                List<TaskVO> vos = redisCache.getCacheList(TASK_REC_EXECUTE_LIST);
                vos = vos.stream().filter(t -> !t.getTaskId().equals(vo.getTaskId())).collect(Collectors.toList());
                if (vos.size() == 0) vos = new ArrayList<>();
                vos.add(vo);
                redisCache.deleteObject(TASK_REC_EXECUTE_LIST);
                redisCache.setCacheList(TASK_REC_EXECUTE_LIST, vos);
                return;
            }
            if (TaskStatusEnum.START_EXECUTE.getKey().equals(vo.getStatus())) {
                List<TaskVO> vos = redisCache.getCacheList(TASK_REC_EXECUTE_LIST);
                vos = vos.stream().filter(t -> !t.getTaskId().equals(vo.getTaskId())).collect(Collectors.toList());
                redisCache.deleteObject(TASK_REC_EXECUTE_LIST);
                if (vos.size() > 0) redisCache.setCacheList(TASK_REC_EXECUTE_LIST, vos);
                List<TaskVO> runVos = redisCache.getCacheList(TASK_REC_RUN_LIST);
                if (Objects.isNull(runVos)) runVos = new ArrayList<>();
                runVos.add(vo);
                redisCache.deleteObject(TASK_REC_RUN_LIST);
                redisCache.setCacheList(TASK_REC_RUN_LIST, runVos);
                return;
            }
            if (TaskStatusEnum.SUSPEND_EXECUTE.getKey().equals(vo.getStatus())) {
                List<TaskVO> vos = redisCache.getCacheList(TASK_REC_RUN_LIST);
                vos = vos.stream().filter(t -> !t.getTaskId().equals(vo.getTaskId())).collect(Collectors.toList());
                redisCache.deleteObject(TASK_REC_RUN_LIST);
                if (vos.size() > 0) redisCache.setCacheList(TASK_REC_RUN_LIST, vos);
                return;
            }
            return;
        }
        KafkaRunnerStatus kafkaAttackStatus = attackRunnerService.getKafkaRunnerStatus();
        if (kafkaAttackStatus == null || !KafkaConstants.TASK_START.equals(kafkaAttackStatus.getStatus())) return;
        List<TaskVO> vos = redisCache.getCacheList(TASK_EXECUTE_LIST);
        boolean exist = vos.stream().anyMatch(t -> t.getTaskId().equals(vo.getTaskId()));
        boolean change = false;
        if (TaskStatusEnum.WAIT_EXECUTE.getKey().equals(vo.getStatus()) && !exist && !DELETE_FLAG.equals(vo.getDeleteFlag())) {
            vos.add(vo);
            change = true;
        }
        if ((!TaskStatusEnum.WAIT_EXECUTE.getKey().equals(vo.getStatus()) && exist) || DELETE_FLAG.equals(vo.getDeleteFlag())) {
            vos.removeIf(t -> t.getTaskId().equals(vo.getTaskId()));
            change = true;
        }
        if (!change) return;
        redisCache.deleteObject(TASK_EXECUTE_LIST);
        if (vos.size() > 0) redisCache.setCacheList(TASK_EXECUTE_LIST, vos);
    }

    /**
     * Redis添加锁定行动列表
     *
     * @param workingMode
     */
    @Override
    public void getTaskExecute(Integer workingMode) {
        deleteTaskExecute();
        LambdaQueryWrapper<Task> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Task::getWorkingMode, workingMode);
        wrapper.eq(Task::getStatus, TaskStatusEnum.WAIT_EXECUTE.getKey());
        wrapper.ne(Task::getDeleteFlag, DELETE_FLAG);
        List<Task> tasks = mapper.selectList(wrapper);
        if (tasks.size() == 0) return;
        List<TaskVO> vos = tasks.stream().map(this::convertVO).collect(Collectors.toList());
        redisCache.setCacheList(TASK_EXECUTE_LIST, vos);
    }

    @Override
    public void getRecTaskExecute() {
        deleteRecTaskExecute();
        LambdaQueryWrapper<Task> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Task::getWorkingMode, WORKING_MODE_4);
        wrapper.eq(Task::getStatus, TaskStatusEnum.WAIT_EXECUTE.getKey());
        wrapper.ne(Task::getDeleteFlag, DELETE_FLAG);
        List<Task> tasks = mapper.selectList(wrapper);
        if (tasks.size() == 0) return;
        List<TaskVO> vos = tasks.stream().map(this::convertVO).collect(Collectors.toList());
        redisCache.setCacheList(TASK_REC_EXECUTE_LIST, vos);
    }

    @Override
    public void deleteTaskExecute() {
        redisCache.deleteObject(TASK_EXECUTE_LIST);
    }

    @Override
    public void deleteRecTaskExecute() {
        redisCache.deleteObject(TASK_REC_EXECUTE_LIST);
    }

    /**
     * 处理Kafka内task结果的通知
     * 0xB6 Ⅰ型
     * 0xB7 Ⅱ型
     * 0xB8 Ⅲ型
     *
     * @param jo
     * @return
     */
    @Override
    public void handleTask(JSONObject jo) {
        try {
            logger.info("行动命令响应0xB6 0xB7 0xB8:{}", jo);

            if (!Objects.equals(sysConfigService.getWorkModel(), RunnerConstants.WORKING_MODE_1)){
                String taskId = jo.getString("taskId");
                if (StringUtils.isEmpty(taskId)) return;
                logger.info("接收行动{}结果，关闭计时器{}", taskId, jo);
                cancelTimeoutHandle(taskId);
                //板子内通知行动启动失败
//            Integer status = jo.getInteger("status");
//            if (TASK_0_STATUS.equals(status)) {
//                Task task = this.getTaskByTaskId(taskId);
//                task.setStatus(TaskStatusEnum.SUSPEND_EXECUTE.getKey());
//                task.setFinishTime(new Date());
//                TaskStatisticalInfoVO info = this.getTaskStatisticalInfo(task.getTaskId());
//                if (Objects.nonNull(info)) task.setResult(info.getResult() ? EXECUTE_SUCCEED : EXECUTE_FAIL);
//                this.updateTaskStatusAndSend(task);
//                logger.info("下发回调执行失败，中止行动，taskId:{}", task.getTaskId());
//                evalService.estimateTaskProcessEval(task.getTaskId(), null, null, 255);
//                sendStringMessageAll(sendJsonToString(ATTACK_TASK_1_STATUS, convertVO(task), "error", "下发回调执行失败，中止行动"), false);
//            }
            }
        } catch (Exception e) {
            log.error("HandleTask Exception", e);
        }
    }

    /**
     * 根据taskIds获取行动VO列表
     *
     * @param taskIds
     * @return
     */
    @Override
    public List<TaskVO> getVoListByTaskIds(List<String> taskIds) {
        List<Task> tasks = this.getListByTaskIds(taskIds);
        return tasks.stream()
                .map(this::convertVO)
                .collect(Collectors.toList());
    }

    /**
     * 根据taskId获取行动VO
     *
     * @param taskId
     * @return
     */
    @Override
    public TaskVO getVoByTaskId(String taskId) {
        return convertVO(this.getTaskByTaskId(taskId));
    }

    public Task getTaskByTaskId(String taskId) {
        if (StringUtils.isEmpty(taskId)) return null;
        LambdaQueryWrapper<Task> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Task::getTaskId, taskId);
        return mapper.selectOne(wrapper);
    }

    /**
     * 根据taskIds获取行动列表
     *
     * @param taskIds
     * @return
     */
    @Override
    public List<Task> getListByTaskIds(List<String> taskIds) {
        if (taskIds.size() == 0) return new ArrayList<>();
        LambdaQueryWrapper<Task> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(Task::getTaskId, taskIds);
        return mapper.selectList(wrapper);
    }

    /**
     * TODO:要改
     * 评估报告里的评估结果
     *
     * @param taskId
     * @return
     */
    @Override
    public TaskStatisticalInfoVO getTaskStatisticalInfo(String taskId) {
        if (StringUtils.isEmpty(taskId)) return null;
        Task task = getTaskByTaskId(taskId);
        if (Objects.isNull(task)) return null;
        List<TaskProcessEval> evalList = taskProcessEvalService.getByTaskId(taskId, EVAL_TRANSMIT);
        TaskStatisticalInfoVO vo = new TaskStatisticalInfoVO();
        if (WORKING_MODE_4.equals(task.getWorkingMode())) {
            List<TxSignalData> list = txSignalDataService.getByTaskId(task.getTaskId());
            vo.setResult(list.size() > 0 ? SUCCESS : ERROR);
            return vo;
        }
        if (TASK_TYPE_ID_1.equals(task.getWorkingMode())) {
            List<TxSignalData> list = txSignalDataService.getByTaskId(task.getTaskId());
            vo.setResult(list.size() > 0 ? SUCCESS : ERROR);
            return vo;
        }
        if (WORKING_MODE_1.equals(task.getWorkingMode())) {
            vo.setDisturbNum(evalList.stream().filter(e -> INTERFERENCE_TYPE.equals(e.getEvalType())).count());
            List<TaskProcessEval> list = evalList.stream().filter(e -> INTERFERENCE_TYPE.equals(e.getEvalType()) || SPYON_TYPE.equals(e.getEvalType())).collect(Collectors.toList());
            long count = 0L;
            List<InterferenceVO> infoList = new ArrayList<>();
            List<TxSignalData> tsList = txSignalDataService.getByTaskId(taskId);
            for (int i = 1; i < list.size(); i++) {
                TaskProcessEval sEval = list.get(i - 1);
                TaskProcessEval eEval = list.get(i);
                if (sEval.getEvalType().equals(INTERFERENCE_TYPE) && eEval.getEvalType().equals(SPYON_TYPE)) {
                    InterferenceVO info = new InterferenceVO();
                    info.setStartTime(sEval.getCreateTime());
                    info.setEndTime(eEval.getCreateTime());
                    info.setDuration(eEval.getCreateTime().getTime() - sEval.getCreateTime().getTime());
                    Set<Integer> spotBeamId = new HashSet<>();
                    Set<String> frequency = new HashSet<>();
                    Set<String> tbcnid = new HashSet<>();
                    tsList.stream()
                            .filter(s -> s.getCreateTime().toInstant().isAfter(sEval.getCreateTime().toInstant()) && s.getCreateTime().toInstant().isBefore(eEval.getCreateTime().toInstant()))
                            .forEach(s -> {
                                if (Objects.nonNull(s.getSpotBeamId())) spotBeamId.add(s.getSpotBeamId());
                                if (StringUtils.isNotNull(s.getLUpFreq())) frequency.add(s.getLUpFreq());
                                if (StringUtils.isNotNull(s.getSignalTbcnid())) tbcnid.add(s.getSignalTbcnid());
                            });
                    info.setSpotBeamId(spotBeamId.stream().map(String::valueOf).collect(Collectors.joining(",")));
                    info.setFrequency(String.join(",", frequency));
                    info.setTbcnid(String.join(",", tbcnid));
                    infoList.add(info);
                    count++;
                }
            }
            vo.setDisconnectNum(count);
            vo.setResult(count > 0 ? SUCCESS : ERROR);
            vo.setInfoList(infoList);
            return vo;
        }
        if (TASK_TYPE_ID_15.equals(task.getTaskTypeId()) || TASK_TYPE_ID_16.equals(task.getTaskTypeId())) {
            vo.setResult(SUCCESS);
            return vo;
        }
        long count = 0L;
        evalList = taskProcessEvalService.getByTaskId(taskId, EVAL_ESTIMATE);
        if (TASK_TYPE_ID_5.equals(task.getTaskTypeId()))
            count = evalList.stream().filter(e -> REGISTER_SUCCESS_TYPE.equals(e.getEvalType())).count();
        if (TASK_TYPE_ID_6.equals(task.getTaskTypeId()))
            count = evalList.stream().filter(e -> SMS_SUCCESS_TYPE.equals(e.getEvalType())).count();
        if (TASK_TYPE_ID_7.equals(task.getTaskTypeId()))
            count = evalList.stream().filter(e -> PHONE_SUCCESS_TYPE.equals(e.getEvalType())).count();
        if (TASK_TYPE_ID_8.equals(task.getTaskTypeId()))
            count = evalList.stream().filter(e -> IP_SUCCESS_TYPE.equals(e.getEvalType())).count();
        if (count > 0L) vo.setResult(SUCCESS);
        else vo.setResult(ERROR);
        return vo;
    }

    // TODO 优化合并模式
    @Override
    public List<TaskStatusVO> getTaskStatusList(Boolean checkRec) {
        if (Objects.equals(sysConfigService.getWorkModel(),WORKING_MODE_1)){
            List<TaskVO> tasks = redisCache.getCacheList(TASK_EXECUTE_LIST);
            List<TaskStatusVO> vos = new ArrayList<>();
            for (TaskVO task : tasks) {
                TaskStatusVO vo = new TaskStatusVO();
                BeanUtils.copyProperties(task, vo);
                vo.setStatusLabel(taskStatusService.getStatus(vo.getStatus()));
                vos.add(vo);
            }
            return vos;
        }else {
            List<TaskVO> tasks = new ArrayList<>();
            if (Objects.nonNull(checkRec) && checkRec) tasks = redisCache.getCacheList(TASK_REC_EXECUTE_LIST);
            else tasks = redisCache.getCacheList(TASK_EXECUTE_LIST);
            List<TaskStatusVO> vos = new ArrayList<>();
            for (TaskVO task : tasks) {
                TaskStatusVO vo = new TaskStatusVO();
                BeanUtils.copyProperties(task, vo);
                vo.setStatusLabel(taskStatusService.getStatus(vo.getStatus()));
                vos.add(vo);
            }
            return vos;
        }
    }

    /**
     * TODO:要改
     * 任务下发
     *
     * @param task
     * @param start
     */
    public void taskCommand(Task task, Integer start, Boolean isTiming) {
        if (StringUtils.isNull(task)) return;
        SendTask sendTask = new SendTask();
        sendTask.setAttackRunnerId(task.getRunnerId());
        sendTask.setAttackRunnerType(task.getWorkingMode());
        if (WORKING_MODE_1.equals(task.getWorkingMode())) {
            Task1Config config = new Task1Config();
            config.setTaskId(task.getTaskId());
            config.setInterferenceChannel(attackChannelService.getChannelNoByTaskId(task.getTaskId()));
            config.setStart(start);
            config.setImsi(task.getImsi());
            config.setSid(task.getSid());
            config.setInterferenceTime(task.getIntervalTime());
            config.setAltitude(task.getSAltitude());
            if (StringUtils.isNotEmpty(task.getTbcnid())) config.setTbcnid(hexToInteger(task.getTbcnid()));
            if (StringUtils.isNotEmpty(task.getSpotBeamId())) {
                config.setSpotBeamId(task.getSpotBeamId());
            }
            sendTask.setTaskConfig(config);
        }
        if (WORKING_MODE_2.equals(task.getWorkingMode())) {
            Task2Config config = new Task2Config();

            config.setTaskId(task.getTaskId());
            config.setStart(start);
            config.setImsi(task.getImsi());
            config.setSatelliteSimulateTaskType(SatelliteSimulateTaskTypeEnum.getValue(task.getTaskTypeId()));

            if (TASK_TYPE_ID_6.equals(task.getTaskTypeId())) {
                String type = sysConfigService.getValue(SMS_SEND_NUM_TYPE);
                if (StringUtils.isNotEmpty(type)) config.setSmsSendNumType(Integer.valueOf(type));
                String planId = sysConfigService.getValue(SMS_SEND_NUMBER_PLAN_ID);
                if (StringUtils.isNotEmpty(planId)) config.setSmsSendNumberPlanId(Integer.valueOf(planId));
                config.setSmsSendTime(generationSmsSendTime());

                config.setSmsMsg(task.getSmsContent());
                config.setSmsTheOtherSideNum(task.getCalledNumber());
                config.setSmsServiceCenterNum(sysConfigService.getValue(SMS_SERVICE_CENTER_NUM));
            }

            if (TASK_TYPE_ID_7.equals(task.getTaskTypeId())) config.setCallingPhoneNum(task.getCalledNumber());

            if (TASK_TYPE_ID_15.equals(task.getTaskTypeId())) {
                config.setFwdBearType(task.getBearType());
                config.setFwdInterferenceFrequency(task.getLDownFreq());
            }
            sendTask.setTaskConfig(config);
        }
        if (WORKING_MODE_3.equals(task.getWorkingMode())) {
            Task3Config config = new Task3Config();

            config.setTaskId(task.getTaskId());
            config.setGlobalFreq(satelliteService.getGlobalFreqById(task.getSatelliteId()));
            config.setImsi(task.getImsi());
            config.setImeisv(task.getImei());
            config.setSimulateTaskType(SimulatTaskTypeEnum.getValue(task.getTaskTypeId()));
            config.setIaiVersion(task.getIaiVersion());
            config.setUeClass(task.getUeClass());

            if (StringUtils.isNotEmpty(task.getSpotBeamId())) {
                List<Integer> ids = Arrays.stream(task.getSpotBeamId().toString()
                                .split(","))
                        .map(Integer::valueOf)
                        .collect(Collectors.toList());
                config.setRegionalSpotBeamId(ids.get(0));
            }

            config.setLongitude(task.getSLongitude());
            config.setLatitude(task.getSLatitude());
            config.setAltitude(task.getSAltitude());
            config.setMLongitude(task.getMLongitude());
            config.setMLatitude(task.getMLatitude());
            config.setRegionSid(task.getSid());

            config.setImsiKeyKi(task.getKiAes());
            config.setImsiKeyOpc(task.getOpcAes());

            config.setStart(start);
            config.setAltitude(task.getSAltitude());

            if (TASK_TYPE_ID_6.equals(task.getTaskTypeId())) {
                config.setTargetPhoneNum(task.getCalledNumber());
                config.setShortMessageData(task.getSmsContent());
                config.setSmsServiceCenterNum(sysConfigService.getValue(SMS_SERVICE_CENTER_NUM));
            }
            if (TASK_TYPE_ID_7.equals(task.getTaskTypeId())) config.setTargetPhoneNum(task.getCalledNumber());
            if (TASK_TYPE_ID_8.equals(task.getTaskTypeId())) config.setTargetComputerIpAddr(task.getIp());
            sendTask.setTaskConfig(config);
        }
        producerService.commandTask(sendTask);
        //先清除计时器，没有就不清
        //创建计时器，增加超时处理
        if (isTiming) taskTimeoutHandle(task.getTaskId(), start, task.getWorkingMode());
    }

    public void taskTimeoutHandle(String taskId, Integer status, Integer workingMode) {

        ScheduledExecutorService scheduler = null;
        ScheduledFuture<?> schedule = null;
        if (WORKING_MODE_1.equals(workingMode)) {
            if (Objects.isNull(taskId) || Objects.isNull(status) || Objects.isNull(workingMode)) {
                logger.error("taskTimeoutHandle必要参数缺失taskId：{}，status：{}，workingMode：{}", taskId, status, workingMode);
                return;
            }
            // 创建一个单线程的调度程序
            scheduler = Executors.newSingleThreadScheduledExecutor();
            logger.info("发送行动{}指令{}启动计时器", taskId, status);
            // 使用 schedule 方法延迟60秒执行任务
            schedule = scheduler.schedule(() -> {
                logger.info("计时器内的超时，需要关闭行动tid:{}", taskId);
//            stopTask(taskId, ERROR_MSG,"行动执行超时，请检查装填模块！");
                removeScheduledFuture(taskId);
            }, 60, TimeUnit.SECONDS);

        } else {
            // 创建一个单线程的调度程序
            scheduler = Executors.newSingleThreadScheduledExecutor();
            logger.info("发送行动{}指令{}启动计时器", taskId, status);
            // 使用 schedule 方法延迟60秒执行任务
            schedule = scheduler.schedule(() -> {
                logger.info("计时器内的验证{}状态{}", taskId, status);
                Task task = this.getTaskByTaskId(taskId);
                if (Objects.isNull(task)) return;
                if (TASK_START.equals(status)) {
                    if (TaskStatusEnum.START_EXECUTE.getKey().equals(task.getStatus())) return;
                    task.setStatus(TaskStatusEnum.SUSPEND_EXECUTE.getKey());
                    task.setFinishTime(new Date());
                    TaskStatisticalInfoVO info = this.getTaskStatisticalInfo(task.getTaskId());
                    if (Objects.nonNull(info)) task.setResult(info.getResult() ? EXECUTE_SUCCEED : EXECUTE_FAIL);
                    mapper.updateById(task);
                    logger.info("行动启动超时taskId：{}", taskId);
                    cancelTimeoutHandle(taskId);
                    evalService.estimateTaskProcessEval(task.getTaskId(), null, null, 255);
                    sendStringMessageAll(sendJsonToString(ATTACK_TASK_1_STATUS, convertVO(task), "error", "行动启动超时"), false);
                }
                if (TASK_STOP.equals(status)) {
                    if (TaskStatusEnum.SUSPEND_EXECUTE.getKey().equals(task.getStatus())) return;
                    logger.info("行动停止超时taskId：{}", taskId);
                    task.setStatus(TaskStatusEnum.SUSPEND_EXECUTE.getKey());
                    task.setFinishTime(new Date());
                    TaskStatisticalInfoVO info = this.getTaskStatisticalInfo(task.getTaskId());
                    if (Objects.nonNull(info)) task.setResult(info.getResult() ? EXECUTE_SUCCEED : EXECUTE_FAIL);
                    mapper.updateById(task);
                    logger.info("行动启动超时taskId：{}", taskId);
                    cancelTimeoutHandle(taskId);
                    evalService.estimateTaskProcessEval(task.getTaskId(), null, null, 255);
                    sendStringMessageAll(sendJsonToString(ATTACK_TASK_1_STATUS, convertVO(task), "error", "行动停止超时"), false);
                }
            }, 60, TimeUnit.SECONDS);
        }

        TaskScheduledFuture future = new TaskScheduledFuture();
        future.setTaskId(taskId);
        future.setStatus(status);
        future.setWorkingMode(workingMode);
        future.setScheduledFuture(schedule);
        addScheduledFuture(future);
        // 关闭调度程序，避免额外的资源占用
        scheduler.shutdown();
    }



    /**
     * 根据taskId取消计时器
     * <p>
     * /**
     * 根据taskId获取定时任务对象
     *
     * @param taskId
     * @return
     */
    public TaskScheduledFuture getScheduledFuture(String taskId) {
        if (Objects.isNull(taskId)) return null;
        return taskScheduledFutures
                .stream()
                .filter(taskScheduledFuture -> taskId.equals(taskScheduledFuture.getTaskId()))
                .findFirst()
                .orElse(null);
    }

    /**
     * 添加定时任务对象
     *
     * @param taskScheduledFuture
     */
    public void addScheduledFuture(TaskScheduledFuture taskScheduledFuture) {
        if (Objects.isNull(taskScheduledFuture) || Objects.isNull(taskScheduledFuture.getTaskId())) return;
        //先清除计时器
        clearScheduledFuture(taskScheduledFuture.getTaskId());
        taskScheduledFutures.add(taskScheduledFuture);
    }

    /**
     * 根据taskId清除定时任务对象
     * 取消计时器
     * 清除列表
     *
     * @param taskId
     */
    public void clearScheduledFuture(String taskId) {
        if (Objects.isNull(taskId)) return;
        cancelTimeoutHandle(taskId);
        removeScheduledFuture(taskId);
    }

    @Override
    public List<TaskScheduledFuture> getAllScheduledFuture() {
        return this.taskScheduledFutures;
    }

    @Override
    public void endTask(Task task) {
        saveOrUpdateTask(task);
    }

    /**
     * 根据taskId取消计时器（不清除列表）
     *
     * @param taskId
     */
    public void cancelTimeoutHandle(String taskId) {
        if (StringUtils.isEmpty(taskId)) return;
        TaskScheduledFuture taskScheduledFuture = this.getScheduledFuture(taskId);
        if (Objects.isNull(taskScheduledFuture) || Objects.isNull(taskScheduledFuture.getScheduledFuture())) return;
        taskScheduledFuture.getScheduledFuture().cancel(false);
        this.removeScheduledFuture(taskId);
    }

    /**
     * 取消全部的计时器
     */
    @Override
    public void cancelAllTimeoutHandle() {
        taskScheduledFutures.forEach(taskScheduledFuture -> {
            this.cancelTimeoutHandle(taskScheduledFuture.getTaskId());
        });
    }


    /**
     * 根据taskId删除定时任务对象
     * 取消计时器
     * 清除列表
     *
     * @param taskId
     */
    public void removeScheduledFuture(String taskId) {
        if (Objects.isNull(taskId)) return;
        taskScheduledFutures.removeIf(taskScheduledFuture -> taskId.equals(taskScheduledFuture.getTaskId()));
    }

    public void removeAllScheduledFuture() {
        taskScheduledFutures.clear();
    }

    /**
     * 验证参数满足条件
     *
     * @param task
     * @return
     */
    public Boolean checkTaskStatus(Task task) {
        if (WORKING_MODE_1.equals(task.getWorkingMode())) {
            if (TASK_TYPE_ID_1.equals(task.getTaskTypeId()) || TASK_TYPE_ID_2.equals(task.getTaskTypeId())) {
                if (Objects.nonNull(task.getImsi())) return true;
                if (Objects.nonNull(task.getTbcnid()) && Objects.nonNull(task.getSpotBeamId())) return true;
                return false;
            }
            if (TASK_TYPE_ID_3.equals(task.getTaskTypeId())) {
                if (Objects.nonNull(task.getSpotBeamId())) return true;
                return false;
            }
        }
        if (WORKING_MODE_2.equals(task.getWorkingMode())) {
            if (StringUtils.isEmpty(task.getName())) return false;
            if (StringUtils.isEmpty(task.getImsi())) return false;
            if (TASK_TYPE_ID_16.equals(task.getTaskTypeId())) return true;
            if (TASK_TYPE_ID_15.equals(task.getTaskTypeId()) && Objects.isNull(task.getBearType())) return false;
            if (TASK_TYPE_ID_15.equals(task.getTaskTypeId()) && Objects.isNull(task.getLDownFreq())) return false;
            if (TASK_TYPE_ID_15.equals(task.getTaskTypeId())) return true;
            if (Objects.isNull(task.getTxPower())) return false;
            if (StringUtils.isEmpty(task.getCalledNumber())) return false;
            if (TASK_TYPE_ID_7.equals(task.getTaskTypeId())) return true;
            if (StringUtils.isEmpty(task.getSmsContent())) return false;
            if (TASK_TYPE_ID_6.equals(task.getTaskTypeId())) return true;
        }
        if (WORKING_MODE_3.equals(task.getWorkingMode())) {
            if (StringUtils.isEmpty(task.getName())) return false;
            if (Objects.isNull(task.getTxPower())) return false;
            if (StringUtils.isEmpty(task.getImsi())) return false;
            if (StringUtils.isEmpty(task.getImei()) || task.getImei().length() != 16) return false;
            if (Objects.isNull(task.getUeClass())) return false;
            if (Objects.isNull(task.getIaiVersion())) return false;
            if (Objects.isNull(task.getSLongitude())) return false;
            if (Objects.isNull(task.getSLatitude())) return false;
            if (Objects.isNull(task.getSAltitude())) return false;
            if (Objects.isNull(task.getMLongitude())) return false;
            if (Objects.isNull(task.getMLatitude())) return false;
            if (Objects.isNull(task.getSpotBeamId())) return false;
            if (Objects.isNull(task.getSatelliteId())) return false;
            if (StringUtils.isEmpty(task.getCallerNumber())) return false;
            if (TASK_TYPE_ID_5.equals(task.getTaskTypeId()) || TASK_TYPE_ID_8.equals(task.getTaskTypeId())) return true;
            if (StringUtils.isEmpty(task.getCalledNumber())) return false;
            if (TASK_TYPE_ID_7.equals(task.getTaskTypeId())) return true;
            if (StringUtils.isEmpty(task.getSmsContent())) return false;
            if (TASK_TYPE_ID_6.equals(task.getTaskTypeId())) return true;
        }  if (WORKING_MODE_4.equals(task.getWorkingMode())) {
            if (StringUtils.isEmpty(task.getName())) return false;
            if (StringUtils.isEmpty(task.getImsi())) return false;
//            if (StringUtils.isEmpty(task.getImei())) return false;
            if (StringUtils.isNotEmpty(task.getSpotBeamId())) return true;
        }
        return false;
    }

    public TaskVO convertVO(Task task) {
        if (StringUtils.isNull(task)) return null;
        TaskVO vo = new TaskVO();
        BeanUtils.copyProperties(task, vo);
        vo.setSatelliteName(vo.getSatelliteName());
        vo.setNoradId(vo.getNoradId());
        vo.setStatusLabel(vo.getStatusLabel());
        vo.setResultLabel(vo.getResultLabel());
        vo.setTaskTypeLabel(vo.getTaskTypeLabel());
        return vo;
    }


    @Override
    public void verifyTaskStatusI() {
        // TODO:需要修改
        //获取库内非停止模式状态(开始执行中、执行中、中止执行中)
        List<Task> taskList = getNoResultTaskList();
        //获取Redis内存储的攻击相关的状态
        KafkaRunnerStatus attackStatus = attackRunnerService.getKafkaRunnerStatus();
        //装填模块没有上报心跳且没有行动定时任务同时库内也不存在非停止行动状态那么不处理
        if (Objects.isNull(attackStatus) && taskScheduledFutures.size() == 0 && taskList.size() == 0) return;

        //装填模块超时处理
        if (Objects.isNull(attackStatus)) {
            //存在定时任务,关闭所有的定时任务
            if (taskScheduledFutures.size() > 0){
                taskScheduledFutures.forEach(taskScheduledFuture -> {
                    String taskId = taskScheduledFuture.getTaskId();
//                    stopTask(taskId,ERROR_MSG,"装填模块超时，请检查装填模块");
                    switchReconnaissance(taskId);
                    attackChannelService.sendChannel();
                    logger.error("装填模块超时,清除存在定时任务,rid:{},start:{}", taskId, taskScheduledFuture.getStatus());
                });
                cancelAllTimeoutHandle();
                removeAllScheduledFuture();
                return;
            }
            //存在非停止模式状态
            taskList.forEach(task -> {
                String taskId = task.getTaskId();
//                stopTask(taskId,ERROR_MSG,"装填模块超时，请检查装填模块");
                switchReconnaissance(taskId);
                attackChannelService.sendChannel();
                logger.error("装填模块超时,处理非停止行动状态,tid:{}", taskId);
            });
            return;
        }

        //装填模块运行中
        //根据上报的行动ID获取库内的状态
        List<String> taskIds = attackStatus.getRunTaskIdList();

        taskList.forEach(task -> {
            if (Objects.isNull(task) || Objects.isNull(task.getTaskId())) return;
            TaskScheduledFuture scheduledFuture = getScheduledFuture(task.getTaskId());
            if (Objects.isNull(scheduledFuture)){
                //不存在计时器
                if (!taskIds.contains(task.getTaskId()) && TaskStatusEnum.START_EXECUTE.getKey().equals(task.getStatus())){
                    //装填模块没运行，但是库内是运行中
                    //处理库内脏数据
//                    stopTask(task.getTaskId(),null,null);
                    switchReconnaissance(task.getTaskId());
                    attackChannelService.sendChannel();
                    return;
                }
                if (taskIds.contains(task.getTaskId()) && !TaskStatusEnum.START_EXECUTE.getKey().equals(task.getStatus())){
                    //有相关指令就不要处理了防止重复处理
                    if (Objects.nonNull(getCommandInstructTask(task.getTaskId())))return;
                    //装填模块运行，但是库内不是运行中
                    //处理装填模块内的脏行动
                    addCommandInstructTask(new CommandInstructTask(TASK_STOP,task.getTaskId(),task,false));
                }
            }else {
                //存在计时器
                if (taskIds.contains(task.getTaskId()) && TASK_START.equals(scheduledFuture.getStatus())){
                    startTask(task);
                    logger.info("行动启动成功：{}", task.getTaskId());
                    clearScheduledFuture(task.getTaskId());
                    attackChannelService.sendChannel();
                }
                if (!taskIds.contains(task.getTaskId()) && TASK_STOP.equals(scheduledFuture.getStatus())){
//                    stopTask(task.getTaskId(),null,null);
                    switchReconnaissance(task.getTaskId());
                    logger.info("行动停止成功：{}", task.getTaskId());
                    clearScheduledFuture(task.getTaskId());
                    attackChannelService.sendChannel();
                }
            }
        });
    }

    @Override
    public void verifyTaskStatusII() {
        KafkaRunnerStatus attackStatus = attackRunnerService.getKafkaRunnerStatus();
        if (Objects.isNull(attackStatus) || KafkaConstants.TASK_STOP.equals(attackStatus.getStatus())) return;
        //板子内正在执行的行动
        List<String> taskIds = attackStatus.getRunTaskIdList();
        //获取没有结果的行动列表
        List<Task> list = getNoResultTaskList(attackStatus.getAttackRunnerType());
        //修改库内数据与板子内一致
        list.forEach(task -> {
            if (Objects.isNull(task)) return;
            //有计时器存在的不参与评估
            TaskScheduledFuture scheduledFuture = getScheduledFuture(task.getTaskId());
            if (Objects.nonNull(scheduledFuture)) return;
            //行动状态是开始执行中，板子内运行的行动列表内包含taskId,将状态开始执行中变为执行中
            if (TaskStatusEnum.START_EXECUTE_IN.getKey().equals(task.getStatus()) && taskIds.contains(task.getTaskId())) {
                task.setStatus(TaskStatusEnum.START_EXECUTE.getKey());
                this.updateTaskStatusAndSend(task);
                if (WORKING_MODE_1.equals(attackStatus.getAttackRunnerType()))
                    txSignalDataService.saveBatchData(signalDataService.getSignalByImsi(task.getImsi()), task.getTaskId());
                sendStringMessageAll(sendJsonToString(ATTACK_TASK_1_STATUS, convertVO(task), null, null), false);
                return;
            }
//            if (TASK_4_STATUS.equals(task.getStatus()) && !taskIds.contains(task.getTaskId())) {
//                task.setStatus(TASK_10_STATUS);
//                task.setFinishTime(new Date());
//                TaskStatisticalInfoVO info = this.getTaskStatisticalInfo(task.getTaskId());
//                if (Objects.nonNull(info)) task.setResult(info.getResult() ? EXECUTE_SUCCEED : EXECUTE_FAIL);
//                this.updateTaskStatusAndSend(task);
//                logger.info("库内开始执行中，板子内没有执行，中止行动，taskId:{}，taskIds：{}", task.getTaskId(), taskIds);
//                evalService.estimateTaskProcessEval(task.getTaskId(), null, null, 255);
//                sendStringMessageAll(sendJsonToString(ATTACK_TASK_1_STATUS, convertVO(task), null, null), false);
//                return;
//            }
            if (TaskStatusEnum.START_EXECUTE.getKey().equals(task.getStatus()) && !taskIds.contains(task.getTaskId())) {
                task.setStatus(TaskStatusEnum.SUSPEND_EXECUTE.getKey());
                task.setFinishTime(new Date());
                TaskStatisticalInfoVO info = this.getTaskStatisticalInfo(task.getTaskId());
                if (Objects.nonNull(info)) task.setResult(info.getResult() ? EXECUTE_SUCCEED : EXECUTE_FAIL);
                this.updateTaskStatusAndSend(task);
                logger.info("库内正在执行，但是板子内没有执行，中止行动，taskId:{}，taskIds：{}", task.getTaskId(), taskIds);
                evalService.estimateTaskProcessEval(task.getTaskId(), null, null, 255);
                sendStringMessageAll(sendJsonToString(ATTACK_TASK_1_STATUS, convertVO(task), null, null), false);
                return;
            }
            if (TaskStatusEnum.SUSPEND_EXECUTE_IN.getKey().equals(task.getStatus())) {
                task.setStatus(TaskStatusEnum.SUSPEND_EXECUTE.getKey());
                task.setFinishTime(new Date());
                TaskStatisticalInfoVO info = this.getTaskStatisticalInfo(task.getTaskId());
                if (Objects.nonNull(info)) task.setResult(info.getResult() ? EXECUTE_SUCCEED : EXECUTE_FAIL);
                this.updateTaskStatusAndSend(task);
                evalService.estimateTaskProcessEval(task.getTaskId(), null, null, 255);
                sendStringMessageAll(sendJsonToString(ATTACK_TASK_1_STATUS, convertVO(task), null, null), false);
            }
        });
        //控制板子内没有多余的行动
        List<String> newAddRunTaskIdList = attackStatus.getNewAddRunTaskIdList();
        taskIds.forEach(taskId -> {
            if (newAddRunTaskIdList.contains(taskId)) return;

            Task task = this.getTaskByTaskId(taskId);

            if (Objects.isNull(task)) {
                task = new Task();
                task.setTaskId(taskId);
                task.setRunnerId(attackStatus.getAttackRunnerId());
                task.setWorkingMode(attackStatus.getAttackRunnerType());
                taskCommand(task, TASK_STOP,true);
                logger.info("板子内存在行动库内不存在，中止行动，taskId:{}，taskIds：{}", taskId, taskIds);
                return;
            }
            if (!TaskStatusEnum.START_EXECUTE.getKey().equals(task.getStatus())) {
                logger.info("板子内存在行动库内状态不一致，中止行动，taskId:{}，taskIds：{}", taskId, taskIds);
                taskCommand(task, TASK_STOP,true);
                task.setStatus(TaskStatusEnum.SUSPEND_EXECUTE.getKey());
                task.setFinishTime(new Date());
                TaskStatisticalInfoVO info = this.getTaskStatisticalInfo(task.getTaskId());
                if (Objects.nonNull(info)) task.setResult(info.getResult() ? EXECUTE_SUCCEED : EXECUTE_FAIL);
                this.updateTaskStatusAndSend(task);
                evalService.estimateTaskProcessEval(task.getTaskId(), null, null, 255);
                sendStringMessageAll(sendJsonToString(ATTACK_TASK_1_STATUS, convertVO(task), null, null), false);
            }
        });
    }

    public TaskVO switchReconnaissance(String tid) {
        if (Objects.isNull(tid)) return null;
        Task task = getTaskByTaskId(tid);
        if (Objects.isNull(task)) {
            logger.info("行动不存在");
            return null;
        }
        //TODO:要改
        //对之前的结果进行评估
//        TaskStatisticalInfoVO info = this.getTaskStatisticalInfo(task.getTaskId());
//        if (Objects.nonNull(info)) task.setResult(info.getResult() ? EXECUTE_SUCCEED : EXECUTE_FAIL);
        task.setStatus(TaskStatusEnum.START_EXECUTE.getKey());
        task.setTaskTypeId(TASK_TYPE_ID_1);
        TaskVO vo = saveOrUpdateTask(task);
//        handleTaskExecute(vo);
        return vo;
    }

    private CommandInstructTask getCommandInstructTask(String taskId) {
        if (Objects.isNull(taskId)) return null;
        return commandInstructTaskList
                .stream()
                .filter(commandInstructTask -> taskId.equals(commandInstructTask.getTaskId()))
                .findFirst()
                .orElse(null);
    }

    private void addCommandInstructTask(CommandInstructTask commandInstructTask) {
        if (Objects.isNull(commandInstructTask)
                || Objects.isNull(commandInstructTask.getTaskId())
                || Objects.isNull(commandInstructTask.getTask())
                || Objects.isNull(commandInstructTask.getStart())
                || Objects.isNull(commandInstructTask.getIsTiming())) return;
        //先清除防止重复
        removeCommandInstructTask(commandInstructTask.getTaskId());
        commandInstructTaskList.add(commandInstructTask);
    }

    public void removeCommandInstructTask(String taskId) {
        if (Objects.isNull(taskId)) return;
        commandInstructTaskList.removeIf(instructTask -> taskId.equals(instructTask.getTaskId()));
    }

    public void removeAllCommandInstructTask() {
        commandInstructTaskList.clear();
    }

    @Override
    public void commandInstructTaskList() {
        //获取Redis内存储的攻击相关的状态
        KafkaRunnerStatus attackStatus = attackRunnerService.getKafkaRunnerStatus();
        if (Objects.isNull(attackStatus)) {
            removeAllCommandInstructTask();
            return;
        }
        List<Task> taskList = getNoResultTaskList();
        //状态4（开始执行中），状态5（执行中）都需要运行了才可以
//        List<Task> rTask = taskList.stream().filter(task -> TASK_4_STATUS.equals(task.getStatus()) || TASK_2_STATUS.equals(task.getStatus())).collect(Collectors.toList());
        //有需要模式启动，但是模式没有启动，并且没有计时器那么就下发启动
//        if (Objects.isNull(attackStatus.getAttackRunnerId()) && !attackRunnerService.isRunnerScheduledFuture() && taskList.size() > 0){
//            AttackRunnerDTO dto = new AttackRunnerDTO();
//            attackRunnerService.saveRunner(dto);
//            logger.info("模式自动启动");
//            return;
//        }
        if (Objects.nonNull(attackStatus.getAttackRunnerId())) {
            commandInstructTaskList.forEach(command -> {
                taskCommand(command.getTask(), command.getStart(), command.getIsTiming());
            });
            if (commandInstructTaskList.size() > 0) removeAllCommandInstructTask();
        }
//        if (commandInstructTaskList.size() > 0 )removeAllCommandInstructTask();
        if (Objects.nonNull(attackStatus.getAttackRunnerId()) && !attackRunnerService.isRunnerScheduledFuture() && taskList.size() == 0) {
            AttackRunnerDTO dto = new AttackRunnerDTO();
            dto.setRunnerId(attackStatus.getAttackRunnerId());
            attackRunnerService.updateRunner(dto);
            logger.info("模式自动停止");
        }
    }

    private void updateTaskStatusAndSend(Task task) {
        this.updateById(task);
        producerService.sendMessageByTop(KafkaConstants.FEED_BACK_WEAPON_TASK_STATUS, JSONObject.toJSONString(task));
    }

    /**
     * 导出评估报告
     *
     * @param taskId
     * @param response
     */
    @Override
    public void exportEvaluateReport(String taskId, HttpServletResponse response) {
        Map<String, Object> contents = this.getExportEvaluateReportData(taskId);
        XWPFTemplate template = null;
        InputStream templateInput = null;
        try {
            templateInput = getClass().getClassLoader().getResourceAsStream("static/template/template.docx");
            template = XWPFTemplate.compile(templateInput).render(contents);
            response.reset();
            response.setContentType(MediaType.APPLICATION_OCTET_STREAM_VALUE);
            response.setHeader("Content-disposition", "attachment;filename="
                    + (Objects.nonNull(contents.get("name")) ? contents.get("name") : "")
                    + DateFormatUtils.format(new Date(), "yyyyMMddHHmmss") + ".docx");
            OutputStream os = response.getOutputStream();
            template.write(os);
            os.close();
        } catch (Exception e) {
            log.error("文档生成异常！：{}", e.getMessage());
            e.printStackTrace();
        } finally {
            try {
                if (Objects.nonNull(template)) {
                    template.close();
                }
                if (Objects.nonNull(templateInput)) {
                    templateInput.close();
                }
            } catch (Exception e) {
                log.error("关闭数据流报错：{}", e.getMessage());
                e.printStackTrace();
            }
        }
    }

    /**
     * 获取导出文档数据
     *
     * @param taskId
     * @return
     */
    private Map<String, Object> getExportEvaluateReportData(String taskId) {
        Map<String, Object> map = new HashMap<>();
        // 行动主要阶段数据
        List<TaskProcessEval> byTaskId = taskProcessEvalService.getByTaskId(taskId, EVAL_ESTIMATE);
        // 基本数据、配置数据
        Task task = getTaskByTaskId(taskId);
        // 行动过程数据
//        List<AttackSignalData> attackSignalDataList = attackSignalDataService.getByTaskId(new AttackSignalDataDTO(taskId));
//        if (attackSignalDataList.size() >= 500) {
//            attackSignalDataList = attackSignalDataList.subList(0, 500);
//        }

        if (Objects.nonNull(task)) {
            Map maps = JSONObject.parseObject(JSONObject.toJSONString(task), Map.class);
            map.putAll(maps);
        }
        // 表数据1
        try {
            TextRenderData[] head1 = new TextRenderData[]{new TextRenderData("时间"), new TextRenderData("状态")};
            List<TextRenderData[]> textRenderData1 = new ArrayList<>();
            byTaskId.forEach(item -> {
                String title = item.getTitle();
                String time = DateFormatUtils.format(item.getCreateTime(), "yyyy-MM-dd HH:mm:ss");
                TextRenderData[] data = new TextRenderData[]{new TextRenderData(title), new TextRenderData(time)};
                textRenderData1.add(data);
            });
            map.put("showTable1", creatTable(head1, textRenderData1));
        } catch (Exception e) {
            log.error("生成表数据异常！");
        }

        // 表数据2
//        TextRenderData[] head2 = new TextRenderData[]{new TextRenderData("时间"),new TextRenderData("状态")};
//        List<TextRenderData[]> textRenderData2 = new ArrayList<>();
//        byTaskId.forEach(item ->{
//            String title = item.getTitle();
//            String tiem = DateFormatUtils.format(item.getCreateTime(),"yyyy-MM-dd HH:mm:ss");
//            TextRenderData[] data = new TextRenderData[]{new TextRenderData(title),new TextRenderData(tiem)};
//            textRenderData2.add(data);
//        });
//        map.put("showTable2",creatTable(head2,textRenderData2));
        return map;
    }


    /**
     * 生成表
     *
     * @param header
     * @param tableDataList
     * @return
     */
    private Object creatTable(TextRenderData[] header, List<TextRenderData[]> tableDataList) {
        List<RowRenderData> contentData = new ArrayList<>();
        tableDataList.forEach(v -> {
            contentData.add(RowRenderData.build(v));
        });
        RowRenderData headerRow = RowRenderData.build(header);
        return new MiniTableRenderData(headerRow, contentData);
    }

    /**
     * 根据武器任务ID查询任务ID集合
     *
     * @param weaponTaskId
     * @return
     */
    public List<String> selectTaskIdByWeaponTaskIdList(Integer weaponTaskId) {
        if (weaponTaskId == null) {
            return new ArrayList<>();
        }
        return this.baseMapper.selectTaskIdByWeaponTaskIdList(weaponTaskId);
    }

    /**
     * 获取5min之内的执行的Ⅲ型行动的imsi列表
     * 行动状态为开始执行中、执行中、中止执行中、执行完成
     *
     * @return
     */
    @Override
    public Set<String> getWorkingMode3TaskImsi() {
        LambdaQueryWrapper<Task> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Task::getWorkingMode, WORKING_MODE_3)
                .ge(Task::getUpdateTime, LocalDateTime.now().minusMinutes(5))
                .in(Task::getStatus, TaskStatusEnum.START_EXECUTE_IN.getKey(), TaskStatusEnum.START_EXECUTE.getKey(), TaskStatusEnum.SUSPEND_EXECUTE_IN.getKey(), TaskStatusEnum.EXECUTE_FAIL.getKey());
        List<Task> tasks = mapper.selectList(wrapper);
        if (Objects.isNull(tasks)) return new HashSet<>();
        return tasks.stream().filter(item -> StringUtils.isNotEmpty(item.getImsi())).map(Task::getImsi).collect(Collectors.toSet());
    }
}
