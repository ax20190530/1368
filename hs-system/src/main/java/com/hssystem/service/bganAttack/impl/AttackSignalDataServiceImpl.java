package com.hssystem.service.bganAttack.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hssystem.common.redis.RedisCache;
import com.hssystem.dto.bganAttack.AttackSignalDataDTO;
import com.hssystem.mapper.bganAttack.AttackSignalDataMapper;
import com.hssystem.model.bganAttack.AttackSignalData;
import com.hssystem.model.bganAttack.TxSignalData;
import com.hssystem.service.bgan.SignalTypeService;
import com.hssystem.service.bgan.StrictControlService;
import com.hssystem.service.bganAttack.AttackRunnerService;
import com.hssystem.service.bganAttack.AttackSignalDataService;
import com.hssystem.service.bganAttack.TaskProcessEvalService;
import com.hssystem.utils.BeanUtils;
import com.hssystem.utils.ConvertUtils;
import com.hssystem.utils.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

import static com.hssystem.common.constant.AttackSignalDataConstants.*;
import static com.hssystem.common.constant.RedisConstants.REDIS_COLON;
import static com.hssystem.common.constant.RedisConstants.REDIS_SYSTEM_SIGNAL_LIST;
import static com.hssystem.common.constant.RunnerConstants.*;
import static com.hssystem.common.constant.TxSignalDataConstants.IMSI;
import static com.hssystem.common.constant.TxSignalDataConstants.SIGNAL_DIRECTION;
import static com.hssystem.utils.CommonUtils.generationTimeIdCS;
import static com.hssystem.utils.FastJsonUtil.stringToFastJson;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author xxxx
 * @since 2024-03-25
 */
@Service
@Slf4j
public class AttackSignalDataServiceImpl extends ServiceImpl<AttackSignalDataMapper, AttackSignalData> implements AttackSignalDataService {

    @Resource
    AttackSignalDataMapper mapper;

    @Resource
    SignalTypeService signalTypeService;

    @Resource
    TaskProcessEvalService evalService;

    @Resource
    AttackRunnerService attackRunnerService;

    @Resource
    StrictControlService controlService;

    @Resource
    RedisCache redisCache;


    @Override
    public AttackSignalData insert(AttackSignalData signalData) {
        mapper.insert(signalData);
        if (WORKING_MODE_2.equals(attackRunnerService.getRunWorkingMode())){
            TxSignalData txSignalData = new TxSignalData();
            BeanUtils.copyProperties(signalData,txSignalData);
            String key = generationTimeIdCS(new Date());
            if (StringUtils.isNotNull(key))redisCache.setCacheObject(REDIS_SYSTEM_SIGNAL_LIST.concat(REDIS_COLON).concat(key),txSignalData);
        }
        //评估结点
        evalService.estimateTaskProcessEval(signalData.getTaskId(),null,signalData.getId(), signalData.getSignalType());
        return signalData;
    }

    @Override
    public List<AttackSignalData> getByTaskId(AttackSignalDataDTO dto) {
        LambdaQueryWrapper<AttackSignalData> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AttackSignalData::getTaskId,dto.getTaskId());
        wrapper.orderByAsc(AttackSignalData::getId);
        return mapper.selectList(wrapper);
    }

    @Override
    public AttackSignalData handleAttackSignalData(String strData) {
        JSONObject object = stringToFastJson(strData);
        if (object == null)return null;
        AttackSignalData attackSignalData = new AttackSignalData();

        String imsi = object.getString(IMSI);
        attackSignalData.setImsi(imsi);

        attackSignalData.setImportanceLevel(controlService.verifyControl(imsi,null,null,null));

        attackSignalData.setBearType(object.getInteger(BEAR_TYPE));
        attackSignalData.setStartTime(ConvertUtils.StringToLocalDateTime(object.getString(OUT_UTC_TIME)));
        attackSignalData.setUserId(object.getString(USER_ID));
        attackSignalData.setSlotNumber(object.getInteger(SLOT_NUM));
        attackSignalData.setUwType(object.getInteger(UW_DISTRIBUTED_TYPE));
        attackSignalData.setUwEncodeType(object.getInteger(UW_ENCODE_TYPE));
        attackSignalData.setRunnerId(object.getString(ATTACK_RUNNER_ID));
        attackSignalData.setRunnerType(object.getInteger(ATTACK_RUNNER_TYPE));
        attackSignalData.setChannelNo(object.getInteger(CHANNEL_NO));

        attackSignalData.setData(object.getString(DATA));

        attackSignalData.setUserTbcnid(object.getString(DATA_TB_CN_ID));
        attackSignalData.setSignalTbcnid(object.getString(SIGNAL_TB_CN_ID));
        attackSignalData.setPtmsi(object.getString(PTMSI));

        Integer signalDirection = object.getInteger(SIGNAL_DIRECTION);
        attackSignalData.setSignalDirection(signalDirection);

        Integer frequency = object.getInteger(FREQUENCY);

        if (signalDirection == 0)attackSignalData.setLDownFreq(frequency);
        if (signalDirection == 1)attackSignalData.setLUpFreq(frequency);

        attackSignalData.setSpotBeamId(object.getInteger(SPOT_BEAM_ID));

        Integer sigType = object.getInteger(SIGNAL_TYPE);
        attackSignalData.setSignalType(sigType);
        if (sigType != null) attackSignalData.setSignalName(signalTypeService.getSignalTypeById(sigType));
        attackSignalData.setTaskId(object.getString(TASK_ID));
        return insert(attackSignalData);
    }
}
