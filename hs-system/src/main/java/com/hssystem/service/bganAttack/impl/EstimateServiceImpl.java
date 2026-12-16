package com.hssystem.service.bganAttack.impl;

import com.hssystem.common.enums.TaskStatusEnum;
import com.hssystem.common.redis.RedisCache;
import com.hssystem.model.bgan.SignalData;

import com.hssystem.model.bganAttack.TxSignalData;
import com.hssystem.service.bganAttack.*;
import com.hssystem.utils.StringUtils;
import com.hssystem.vo.bganAttack.AttackChannelVO;
import com.hssystem.common.constant.KafkaConstants;
import com.hssystem.common.kafka.model.KafkaRunnerStatus;
import com.hssystem.model.bgan.DeviceLocation;
import com.hssystem.model.bganAttack.AttackRunner;
import com.hssystem.model.bganAttack.Task;
import com.hssystem.service.bgan.DeviceLocationService;
import com.hssystem.service.bgan.SignalDataService;
import com.hssystem.service.bgan.SpotBeamConfService;
import com.hssystem.service.common.GisService;
import com.hssystem.vo.bgan.SpotBeamConfVO;
import com.hssystem.vo.bganAttack.TaskStatusVO;
import com.hssystem.vo.bganAttack.TaskVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

import static com.hssystem.common.constant.TaskConstants.TX_SIGNAL_DATA;
import static com.hssystem.common.constant.RedisConstants.*;
import static com.hssystem.common.constant.RunnerConstants.*;
import static com.hssystem.common.constant.TaskConstants.TASK_STATUS_LIST;
import static com.hssystem.common.ws.WsServerEndpoint.sendJsonToString;
import static com.hssystem.common.ws.WsServerEndpoint.sendStringMessageAll;
import static com.hssystem.utils.CommonUtils.deepCopyList;

@Service
@Slf4j
public class EstimateServiceImpl implements EstimateService {
    @Resource
    RedisCache redisCache;
    @Resource
    AttackChannelService attackChannelService;
    @Resource
    AttackRunnerService attackRunnerService;

    @Resource
    SignalDataService signalDataService;

    @Resource
    TxSignalDataService txSignalDataService;

    @Resource
    TaskStatusService taskStatusService;

    @Resource
    TaskService taskService;

    @Resource
    DeviceLocationService deviceLocationService;

    @Resource
    AdsorbUserService adsorbUserService;

    @Resource
    SpotBeamConfService spotBeamConfService;

    @Resource
    GisService gisService;


    /**
     * 评估任务是否可以执行
     */
    @Override
    public void estimateTaskStatus() {
        KafkaRunnerStatus runnerStatus = attackRunnerService.getKafkaRunnerStatus();
        if (Objects.isNull(runnerStatus) || KafkaConstants.TASK_STOP.equals(runnerStatus.getStatus())) {
            List<TaskVO> recTasks = redisCache.getCacheList(TASK_REC_EXECUTE_LIST);
            List<TaskVO> runTasks = redisCache.getCacheList(TASK_REC_RUN_LIST);
            if (Objects.isNull(runTasks)) runTasks = new ArrayList<>();
            List<TaskVO> oTasks = deepCopyList(recTasks);
            List<TaskStatusVO> vos = new ArrayList<>();
            SpotBeamConfVO spotBeamConf = spotBeamConfService.getSpotBeamConf();
            //侦察同时可以执行4个
            //1.判断波束号是否包含在侦察控守之内
            for (TaskVO task : recTasks) {
                long tCount = runTasks.stream().filter(t -> t.getImsi().equals(task.getImsi())).count();
                List<Integer> ids = Arrays.stream(task.getSpotBeamId().toString()
                                .split(","))
                        .map(Integer::valueOf)
                        .collect(Collectors.toList());
                if (runTasks.size() > 3 || tCount > 0 || (!spotBeamConf.getRegionalSpotBeamId().contains(ids.get(0)) && !spotBeamConf.getNarrowSpotBeamId().contains(ids.get(0))))
                    task.setStatus(TaskStatusEnum.WAIT_EXECUTE.getKey());
                else task.setStatus(TaskStatusEnum.MAY_EXECUTE.getKey());
                TaskStatusVO vo = new TaskStatusVO();
                BeanUtils.copyProperties(task, vo);
                vo.setStatusLabel(taskStatusService.getStatus(vo.getStatus()));
                vos.add(vo);
            }
            if (!recTasks.equals(oTasks)) {
                redisCache.deleteObject(TASK_REC_EXECUTE_LIST);
                if (recTasks.size() > 0) redisCache.setCacheList(TASK_REC_EXECUTE_LIST, recTasks);
            }
            sendStringMessageAll(sendJsonToString(TASK_STATUS_LIST, vos, null, null), true);
            return;
        }
        Integer workingMode = runnerStatus.getAttackRunnerType();
        //被评估的列表（表格内待执行的状态的task）
        List<TaskVO> tasks = redisCache.getCacheList(TASK_EXECUTE_LIST);
        if (tasks.size() == 0) return;
        List<Task> runTasks = taskService.getListByTaskIds(runnerStatus.getRunTaskIdList());
        if (Objects.isNull(runTasks)) runTasks = new ArrayList<>();
        List<TaskVO> oTasks = deepCopyList(tasks);
        List<TaskStatusVO> vos = new ArrayList<>();
        if (WORKING_MODE_1.equals(workingMode)) {
//            List<SignalData> targetList = signalDataService.getTargetList();
//            Date nowDate = new Date();
            //Ⅰ型同时可以执行4个
            //判断imsi、tbcnid长度是否符合
            for (TaskVO task : tasks) {
                //判断是否有相同imsi执行，有的话将状态变更为待执行
                long tCount = runTasks.stream().filter(t -> t.getImsi().equals(task.getImsi())).count();
                if (runTasks.size() > 3 || tCount > 0 || runnerStatus.getRunTaskIdList().contains(task.getImsi()) || (StringUtils.isNotEmpty(task.getImsi()) &&task.getImsi().length()!=15)  || (StringUtils.isNotEmpty(task.getTbcnid()) &&task.getTbcnid().length()!=3)) task.setStatus(TaskStatusEnum.WAIT_EXECUTE.getKey());
                else task.setStatus(TaskStatusEnum.MAY_EXECUTE.getKey());
                TaskStatusVO vo = new TaskStatusVO();
                BeanUtils.copyProperties(task, vo);
                vo.setStatusLabel(taskStatusService.getStatus(vo.getStatus()));
                vos.add(vo);
            }
            //评估5min信令内imsi是否存在(已废弃)
//            for (TaskVO task : tasks) {
//                //判断是否有相同imsi执行，有的话将状态变更为待执行
//                long tCount = runTasks.stream().filter(t -> t.getImsi().equals(task.getImsi())).count();
//                long count = targetList.stream().filter(s -> task.getImsi().equals(s.getImsi()) && !checkTimeOut(nowDate, s.getCreateTime(), TASK_TIMEOUT_NUM)).count();
//                if (runTasks.size() > 3 || tCount > 0 || runnerStatus.getRunTaskIdList().contains(task.getImsi()) || count == 0)
//                    task.setStatus(TASK_2_STATUS);
//                else task.setStatus(TASK_3_STATUS);
//                TaskStatusVO vo = new TaskStatusVO();
//                BeanUtils.copyProperties(task, vo);
//                vo.setStatusLabel(taskStatusService.getStatus(vo.getStatus()));
//                vos.add(vo);
//            }
        }
        if (WORKING_MODE_2.equals(workingMode)) {
            //Ⅱ型同时可以执行1个
            //1.判断吸附用户列表内状态是否已吸附
            for (TaskVO task : tasks) {
                task.setStatus(TaskStatusEnum.MAY_EXECUTE.getKey());
//                if (runTasks.size() > 0) task.setStatus(TASK_2_STATUS);
//                else {
//                    List<AdsorbUser> adsorbUserList = adsorbUserService.getAdsorbUserList();
//                    AdsorbUser adsorbUser = adsorbUserList.stream().filter(user -> StringUtils.isNotEmpty(user.getImsi()) && user.getImsi().equals(task.getImsi()) && (((TASK_TYPE_ID_6.equals(task.getTaskTypeId()) || TASK_TYPE_ID_7.equals(task.getTaskTypeId())) && user.getStatus() > 1) || (((TASK_TYPE_ID_15.equals(task.getTaskTypeId()) || TASK_TYPE_ID_16.equals(task.getTaskTypeId())) && user.getStatus() < 1)))).findFirst().orElse(null);
//                    if (Objects.nonNull(adsorbUser)) task.setStatus(TASK_3_STATUS);
//                    else task.setStatus(TASK_2_STATUS);
//                }
                TaskStatusVO vo = new TaskStatusVO();
                BeanUtils.copyProperties(task, vo);
                vo.setStatusLabel(taskStatusService.getStatus(vo.getStatus()));
                vos.add(vo);
            }
        }
        if (WORKING_MODE_3.equals(workingMode)) {
            AttackRunner runner = attackRunnerService.getByRid(runnerStatus.getAttackRunnerId());
            DeviceLocation location = deviceLocationService.get();
            if (Objects.isNull(location) || Objects.isNull(location.getLongitude()) || Objects.isNull(location.getLatitude()))
                return;
            //Ⅲ型同时可以执行1个
            //1.判断模式选中卫星ID是否与task内卫星ID一致
            //2.判断实际位置是否在选中的spotBeamId内
            //3.判断时机半小时内没有真实信令出现（我们的信令除外，且真实信令不是注销也不行）
            for (TaskVO task : tasks) {
                task.setStatus(TaskStatusEnum.MAY_EXECUTE.getKey());

//                if (runTasks.size() > 0 || !task.getSatelliteId().equals(runner.getSatelliteId()))
//                    task.setStatus(TASK_2_STATUS);
//                else {
//                    gisService.createSTRtreeBySatelliteId(task.getSatelliteId());
//                    List<Integer> spotBeamIds = gisService.lonLatInPolygon(location.getLongitude(), location.getLatitude(),1);
//                    if (Objects.isNull(spotBeamIds)) continue;
//                    if (StringUtils.isNotEmpty(task.getSpotBeamId())) {
//                        List<Integer> ids = Arrays.stream(task.getSpotBeamId()
//                                        .split(","))
//                                .map(Integer::valueOf)
//                                .collect(Collectors.toList());
//                        if (spotBeamIds.contains(ids.get(0))) task.setStatus(TASK_3_STATUS);
//                    }
//                }
                TaskStatusVO vo = new TaskStatusVO();
                BeanUtils.copyProperties(task, vo);
                vo.setStatusLabel(taskStatusService.getStatus(vo.getStatus()));
                vos.add(vo);
            }
        }
        if (!tasks.equals(oTasks)) {
            redisCache.deleteObject(TASK_EXECUTE_LIST);
            if (tasks.size() > 0) redisCache.setCacheList(TASK_EXECUTE_LIST, tasks);
        }
        sendStringMessageAll(sendJsonToString(TASK_STATUS_LIST, vos, null, null), true);
    }

    /**
     * 评估信令与Task相绑定 绘制过程时候使用
     *
     * @param signalData
     */
    @Override
    public void estimateTaskSignalData(SignalData signalData) {
        KafkaRunnerStatus runnerStatus = attackRunnerService.getKafkaRunnerStatus();
        if (Objects.isNull(runnerStatus)){
            return;
        }
        // TODO 代码合并
        if (WORKING_MODE_1.equals(runnerStatus.getAttackRunnerType())){
            if (Objects.isNull(signalData)) return;
            //如果imsi、signalTbcnid、userTbcnid、spotBeamId都没有就不处理
            if (StringUtils.isEmpty(signalData.getImsi()) && StringUtils.isEmpty(signalData.getSignalTbcnid()) && StringUtils.isEmpty(signalData.getUserTbcnid()) && Objects.isNull(signalData.getSpotBeamId())) return;
            List<AttackChannelVO> voList = attackChannelService.getVoList().stream().filter(vo -> Objects.nonNull(vo.getTaskDetails())).collect(Collectors.toList());
            AttackChannelVO attackChannelVO = voList.stream().filter(vo -> {
                TaskVO details = vo.getTaskDetails();
                String tbcnid = details.getTbcnid();
                List<String> tList = Arrays.asList(tbcnid.split(","));
                String imsi = details.getImsi();
                boolean iEquals = Objects.nonNull(imsi) && imsi.equals(signalData.getImsi());
                Integer spotBeamId = details.getSpotBeamId();
                boolean tEquals = (tList.contains(signalData.getSignalTbcnid()) || tList.contains(signalData.getUserTbcnid())) && spotBeamId.equals(signalData.getSpotBeamId());
                return iEquals || tEquals;
            }).findFirst().orElse(null);
            if (Objects.isNull(attackChannelVO))return;
            TaskVO taskVO = attackChannelVO.getTaskDetails();

            if (Objects.isNull(taskVO))return;
            TxSignalData txSignalData = new TxSignalData();
            BeanUtils.copyProperties(signalData, txSignalData);
            txSignalData.setTaskId(taskVO.getTaskId());
            txSignalDataService.insert(txSignalData);
            sendStringMessageAll(sendJsonToString(TX_SIGNAL_DATA, txSignalData, null, null), true);
        }else {
            if (Objects.isNull(signalData)) return;
            //如果imsi、signalTbcnid、spotBeamId、ptmsi都没有就不处理
            if (StringUtils.isEmpty(signalData.getImsi()) && StringUtils.isEmpty(signalData.getSignalTbcnid()) && Objects.isNull(signalData.getSpotBeamId()) && StringUtils.isEmpty(signalData.getPtmsi()))
                return;
            if (Objects.isNull(runnerStatus) || KafkaConstants.TASK_STOP.equals(runnerStatus.getStatus())) {
                List<TaskVO> tasks = redisCache.getCacheList(TASK_REC_RUN_LIST);
                if (tasks.size() == 0) return;
//        if (WORKING_MODE_1.equals(workingMode)) {}
//        if (WORKING_MODE_2.equals(workingMode)){}
//        if (WORKING_MODE_3.equals(workingMode)){}
                TaskVO task = tasks.stream().filter(t -> t.getImsi().equals(signalData.getImsi())).findFirst().orElse(null);
                if (Objects.isNull(task)) return;
                TxSignalData txSignalData = new TxSignalData();
                BeanUtils.copyProperties(signalData, txSignalData);
                txSignalData.setTaskId(task.getTaskId());
                txSignalDataService.insert(txSignalData);
                sendStringMessageAll(sendJsonToString(TX_SIGNAL_DATA, txSignalData, null, null), true);
                return;
            }
            Integer workingMode = runnerStatus.getAttackRunnerType();
            if (!WORKING_MODE_1.equals(workingMode)) return;
            List<Task> tasks = taskService.getListByTaskIds(runnerStatus.getRunTaskIdList());
            if (tasks.size() == 0) return;
//        if (WORKING_MODE_1.equals(workingMode)) {}
//        if (WORKING_MODE_2.equals(workingMode)){}
//        if (WORKING_MODE_3.equals(workingMode)){}
            Task task = tasks.stream().filter(t -> t.getImsi().equals(signalData.getImsi())).findFirst().orElse(null);

            if (Objects.isNull(task)) return;
            TxSignalData txSignalData = new TxSignalData();
            BeanUtils.copyProperties(signalData, txSignalData);
            txSignalData.setTaskId(task.getTaskId());
            txSignalDataService.insert(txSignalData);
            sendStringMessageAll(sendJsonToString(TX_SIGNAL_DATA, txSignalData, null, null), true);
        }

        if (Objects.isNull(signalData)) return;
        //如果imsi、signalTbcnid、spotBeamId、ptmsi都没有就不处理
        if (StringUtils.isEmpty(signalData.getImsi()) && StringUtils.isEmpty(signalData.getSignalTbcnid()) && Objects.isNull(signalData.getSpotBeamId()) && StringUtils.isEmpty(signalData.getPtmsi()))
            return;
        if (Objects.isNull(runnerStatus) || KafkaConstants.TASK_STOP.equals(runnerStatus.getStatus())) {
            List<TaskVO> tasks = redisCache.getCacheList(TASK_REC_RUN_LIST);
            if (tasks.size() == 0) return;
//        if (WORKING_MODE_1.equals(workingMode)) {}
//        if (WORKING_MODE_2.equals(workingMode)){}
//        if (WORKING_MODE_3.equals(workingMode)){}
            TaskVO task = tasks.stream().filter(t -> t.getImsi().equals(signalData.getImsi())).findFirst().orElse(null);
            if (Objects.isNull(task)) return;
            TxSignalData txSignalData = new TxSignalData();
            BeanUtils.copyProperties(signalData, txSignalData);
            txSignalData.setTaskId(task.getTaskId());
            txSignalDataService.insert(txSignalData);
            sendStringMessageAll(sendJsonToString(TX_SIGNAL_DATA, txSignalData, null, null), true);
            return;
        }
        Integer workingMode = runnerStatus.getAttackRunnerType();
        if (!WORKING_MODE_1.equals(workingMode)) return;
        List<Task> tasks = taskService.getListByTaskIds(runnerStatus.getRunTaskIdList());
        if (tasks.size() == 0) return;
//        if (WORKING_MODE_1.equals(workingMode)) {}
//        if (WORKING_MODE_2.equals(workingMode)){}
//        if (WORKING_MODE_3.equals(workingMode)){}
        Task task = tasks.stream().filter(t -> t.getImsi().equals(signalData.getImsi())).findFirst().orElse(null);
        if (Objects.isNull(task)) return;
        TxSignalData txSignalData = new TxSignalData();
        BeanUtils.copyProperties(signalData, txSignalData);
        txSignalData.setTaskId(task.getTaskId());
        txSignalDataService.insert(txSignalData);
        sendStringMessageAll(sendJsonToString(TX_SIGNAL_DATA, txSignalData, null, null), true);
    }

}
