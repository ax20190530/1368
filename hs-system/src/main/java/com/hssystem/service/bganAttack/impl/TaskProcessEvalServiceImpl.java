package com.hssystem.service.bganAttack.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hssystem.common.enums.AttackStatusEnum;
import com.hssystem.mapper.bganAttack.TaskProcessEvalMapper;
import com.hssystem.model.bganAttack.TaskProcessEval;
import com.hssystem.service.bganAttack.TaskProcessEvalService;
import com.hssystem.utils.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static com.hssystem.common.constant.EvalConstants.*;
import static com.hssystem.common.constant.KafkaConstants.ATTACK_TASK_1_USER_STATUS;
import static com.hssystem.common.constant.LoggerConstants.SYS_USER;
import static com.hssystem.common.constant.SqlConstants.LIMIT_1;
import static com.hssystem.common.constant.TaskProcessEvalConstants.*;
import static com.hssystem.common.ws.WsServerEndpoint.sendJsonToString;
import static com.hssystem.common.ws.WsServerEndpoint.sendStringMessageAll;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author xxxx
 * @since 2024-07-23
 */
@Slf4j
@Service
public class TaskProcessEvalServiceImpl extends ServiceImpl<TaskProcessEvalMapper, TaskProcessEval> implements TaskProcessEvalService {

    Logger logger = LoggerFactory.getLogger(SYS_USER);

    @Resource
    TaskProcessEvalMapper mapper;

    @Override
    public List<TaskProcessEval> getByTaskId(String taskId,Integer source) {
        if (StringUtils.isEmpty(taskId))return new ArrayList<>();
        LambdaQueryWrapper<TaskProcessEval> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(TaskProcessEval::getCreateTime);
        wrapper.eq(TaskProcessEval::getTaskId, taskId);
        wrapper.eq(TaskProcessEval::getSource, source);
        return mapper.selectList(wrapper);
    }

    @Override
    public void estimateTaskProcessEval(String taskId,Long signalDataId,Long attackSignalDataId,Integer signalType) {
        if (StringUtils.isEmpty(taskId) || Objects.isNull(signalType))return;
//        if (signalType == 49)
        AttackStatusEnum attackStatus = AttackStatusEnum.getAttackStatus(signalType);
        if (Objects.isNull(attackStatus))return;
        Integer evalType = this.getLastTypeByTid(taskId,EVAL_ESTIMATE);
        logger.warn("{}=={}=={}=={}",evalType,attackStatus,Objects.equals(attackStatus.getType(), evalType),attackStatus.getType().equals(evalType));
        if (Objects.equals(attackStatus.getType(), evalType) || (Objects.nonNull(evalType) && evalType.equals(24)))return;
        TaskProcessEval eval = new TaskProcessEval(taskId,signalDataId,attackSignalDataId,attackStatus.getType(),signalType,attackStatus.getValue(),EVAL_ESTIMATE);
        mapper.insert(eval);
        sendStringMessageAll(sendJsonToString(ATTACK_TASK_1_USER_STATUS, eval, null, null), true);
    }


    @Override
    public void handleTaskProcessEval(JSONObject jo) {
        if (Objects.isNull(jo)) return;
        String taskId = jo.getString(TASK_ID);
        Integer status = jo.getInteger(STATUS);
        if (StringUtils.isEmpty(taskId) || Objects.isNull(status))return;
        Integer signalType = null;
        if (EVAL_INTERFERENCE.equals(status)) signalType = EVAL_TYPE_INTERFERENCE;
        if (EVAL_TASKSTOP.equals(status)) signalType = EVAL_TYPE_TASKSTOP;
        if (EVAL_SPYON.equals(status)) signalType = EVAL_TYPE_SPYON;
        if (Objects.isNull(signalType))return;
        AttackStatusEnum attackStatus = AttackStatusEnum.getAttackStatus(signalType);
        if (Objects.isNull(attackStatus))return;
        Integer evalType = this.getLastTypeByTid(taskId,EVAL_TRANSMIT);
        if (attackStatus.getType().equals(evalType) || (Objects.nonNull(evalType) && evalType.equals(24)))return;
        TaskProcessEval eval = new TaskProcessEval(taskId,null,null,attackStatus.getType(),signalType,attackStatus.getValue(),EVAL_TRANSMIT);
        mapper.insert(eval);
    }


    /**
     * 根据行动ID获取最后一次的结点Type
     * @param taskId
     * @return
     */
    public Integer getLastTypeByTid(String taskId,Integer source){
        if (StringUtils.isEmpty(taskId))return null;
        LambdaQueryWrapper<TaskProcessEval> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(TaskProcessEval::getCreateTime).last(LIMIT_1);
        wrapper.eq(TaskProcessEval::getTaskId, taskId);
        wrapper.eq(TaskProcessEval::getSource, source);
        TaskProcessEval eval = mapper.selectOne(wrapper);
        if (Objects.isNull(eval))return null;
        return eval.getEvalType();
    }
}
