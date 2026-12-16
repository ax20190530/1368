package com.hssystem.service.bganAttack.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hssystem.common.constant.DataSourceConstants;
import com.hssystem.common.redis.RedisCache;
import com.hssystem.dto.bganAttack.TxSignalDataDTO;
import com.hssystem.mapper.bganAttack.TxSignalDataMapper;
import com.hssystem.model.bgan.SignalData;
import com.hssystem.model.bganAttack.TxSignalData;
import com.hssystem.service.bgan.SignalTypeService;
import com.hssystem.service.bgan.StrictControlService;
import com.hssystem.service.bganAttack.AttackRunnerService;
import com.hssystem.service.bganAttack.TaskProcessEvalService;
import com.hssystem.service.bganAttack.TxSignalDataService;
import com.hssystem.utils.BeanUtils;
import com.hssystem.utils.ConvertUtils;
import com.hssystem.utils.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import static com.hssystem.common.constant.RedisConstants.*;
import static com.hssystem.common.constant.RunnerConstants.WORKING_MODE_2;
import static com.hssystem.common.constant.SignalDataConstants.IMEISV;
import static com.hssystem.common.constant.SignalDataConstants.START_TIME;
import static com.hssystem.common.constant.TaskConstants.TX_SIGNAL_DATA;
import static com.hssystem.common.constant.TxSignalDataConstants.*;
import static com.hssystem.common.ws.WsServerEndpoint.sendJsonToString;
import static com.hssystem.common.ws.WsServerEndpoint.sendStringMessageAll;
import static com.hssystem.utils.CommonUtils.generationTimeIdCS;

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
public class TxSignalDataServiceImpl extends ServiceImpl<TxSignalDataMapper, TxSignalData> implements TxSignalDataService {

    @Resource
    TxSignalDataMapper mapper;

    @Resource
    TaskProcessEvalService evalService;

    @Resource
    StrictControlService controlService;

    @Resource
    SignalTypeService signalTypeService;

    @Resource
    AttackRunnerService attackRunnerService;

    @Resource
    RedisCache redisCache;

    @Override
    public TxSignalData insert(TxSignalData txSignalData) {
        mapper.insert(txSignalData);
        //Ⅱ型模式启动时缓存系统信令
        if (WORKING_MODE_2.equals(attackRunnerService.getRunWorkingMode())){
            String key = generationTimeIdCS(new Date());
            if (StringUtils.isNotNull(key))redisCache.setCacheObject(REDIS_SYSTEM_SIGNAL_LIST.concat(REDIS_COLON).concat(key),txSignalData);
        }
        //评估结点
        evalService.estimateTaskProcessEval(txSignalData.getTaskId(),txSignalData.getId(),null, txSignalData.getSignalType());
        return txSignalData;
    }

    @Override
    public List<TxSignalData> getList() {
        return redisCache.getMultiCacheObject(REDIS_SYSTEM_SIGNAL_LIST);
    }

    @Override
    public void deleteList() {
        redisCache.deleteObjects(REDIS_SYSTEM_SIGNAL_LIST);
    }

    @Override
    public List<TxSignalData> getByTaskId(String taskId) {
        if (StringUtils.isEmpty(taskId))return new ArrayList<>();
        LambdaQueryWrapper<TxSignalData> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TxSignalData::getTaskId, taskId);
        wrapper.orderByAsc(TxSignalData::getId);
        return mapper.selectList(wrapper);
    }

    @Override
    public void handleTxSignalData(JSONObject jo) {
        if (Objects.isNull(jo)) return;
        TxSignalData txSignalData = new TxSignalData();
        String imsi = jo.getString(IMSI);
        txSignalData.setImsi(imsi);

        txSignalData.setImportanceLevel(controlService.verifyControl(imsi,null,null,null));

        txSignalData.setLatitude(jo.getDouble(LATITUDE));
        txSignalData.setLongitude(jo.getDouble(LONGITUDE));

        Integer signalDirection = jo.getInteger(SIGNAL_DIRECTION);
        txSignalData.setSignalDirection(signalDirection);

        String imeisv = jo.getString(IMEISV);
        if (StringUtils.isNotEmpty(imeisv))txSignalData.setImei(imeisv.substring(0, imeisv.length() - 2));
        if (StringUtils.isNotEmpty(imeisv))txSignalData.setImeisv(imeisv);

        String frequency = jo.getString(FREQUENCY);

        if (signalDirection == 0)txSignalData.setLDownFreq(frequency);
        if (signalDirection == 1)txSignalData.setLUpFreq(frequency);

        txSignalData.setSignalTbcnid(jo.getString(SIGNAL_TBCNID));

        Integer signalType = jo.getInteger(SIGNAL_TYPE);
        txSignalData.setSignalType(signalType);

        txSignalData.setSignalName(signalTypeService.getSignalTypeById(signalType));

        txSignalData.setSpotBeamId(jo.getInteger(SPOT_BEAM_ID));

        txSignalData.setPtmsi(jo.getString(PTMSI));

        txSignalData.setBearType(jo.getInteger(BEAR_TYPE));

        txSignalData.setUeClass(jo.getInteger(UE_CLASS));

        txSignalData.setSatelliteId(jo.getInteger(SATELLITE_ID));

        txSignalData.setStartTime(ConvertUtils.StringToLocalDateTime(jo.getString(START_TIME)));
        txSignalData.setTaskId(jo.getString(TASK_ID));

        if (Objects.isNull(txSignalData.getUeClass()) && Objects.nonNull(imsi)){
            String ueStr = imsi.substring(6,9);
            if ("112".equals(ueStr))txSignalData.setUeClass(12);
            if ("114".equals(ueStr))txSignalData.setUeClass(14);
            if ("115".equals(ueStr))txSignalData.setUeClass(13);
        }
        this.insert(txSignalData);
        sendStringMessageAll(sendJsonToString(TX_SIGNAL_DATA, txSignalData, null, null), true);
    }

    @Override
    @DS(DataSourceConstants.BGAN_ATTACK)
    public void saveBatchData(List<SignalData> list,String taskId) {
        if (list.size() == 0 || StringUtils.isEmpty(taskId))return;
        List<TxSignalData> tList = list.stream().map(signalData -> this.toTxSignalData(signalData, taskId)).collect(Collectors.toList());
        this.saveBatch(tList);
    }


    public TxSignalData toTxSignalData(SignalData signalData,String taskId){
        TxSignalData txSignalData = new TxSignalData();
        BeanUtils.copyProperties(signalData,txSignalData);
        txSignalData.setTaskId(taskId);
        return txSignalData;
    }

}
