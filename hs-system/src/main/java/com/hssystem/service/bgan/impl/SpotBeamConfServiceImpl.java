package com.hssystem.service.bgan.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hssystem.common.kafka.model.ControlChannel;
import com.hssystem.common.kafka.model.ControlSpotBeam;
import com.hssystem.common.kafka.service.ProducerService;
import com.hssystem.common.redis.RedisCache;
import com.hssystem.mapper.bgan.SpotBeamConfMapper;
import com.hssystem.model.bgan.DeviceLocation;
import com.hssystem.model.bgan.SpotBeamConf;
import com.hssystem.model.bgan.SpotBeamConfSource;
import com.hssystem.model.bganAttack.Task;
import com.hssystem.model.common.SpotBeamControlResult;
import com.hssystem.service.bgan.*;
import com.hssystem.service.common.GisService;
import com.hssystem.service.system.DevOpsService;
import com.hssystem.utils.StringUtils;
import com.hssystem.vo.bgan.SatelliteVO;
import com.hssystem.vo.bgan.SpotBeamConfVO;
import com.hssystem.vo.bganAttack.TaskVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Objects;

import static com.hssystem.common.constant.KafkaConstants.*;
import static com.hssystem.common.constant.RedisConstants.*;
import static com.hssystem.common.constant.SqlConstants.LIMIT_1;
import static com.hssystem.common.constant.TaskConstants.SPOT_BEAM_CONTROL_TYPE;
import static com.hssystem.common.ws.WsServerEndpoint.sendJsonToString;
import static com.hssystem.common.ws.WsServerEndpoint.sendStringMessageAll;
import static com.hssystem.utils.CheckUtils.checkIntegerList;
import static com.hssystem.utils.ConvertUtils.IntegerListToString;
import static com.hssystem.utils.ConvertUtils.StringToIntegerList;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author xxxx
 * @since 2024-03-02
 */
@Service
@Slf4j
public class SpotBeamConfServiceImpl extends ServiceImpl<SpotBeamConfMapper, SpotBeamConf> implements SpotBeamConfService {

    @Resource
    SpotBeamConfMapper mapper;

    @Resource
    RedisCache redisCache;

    @Resource
    ProducerService producerService;

    @Resource
    SpotBeamConfSourceService spotBeamConfSourceService;

    @Resource
    SatelliteService satelliteService;

    @Resource
    DeviceLocationService deviceLocationService;

    @Resource
    GisService gisService;

    @Resource
    DevOpsService devOpsService;

    @Override
    public SpotBeamConfVO getSpotBeamConf(){
        SpotBeamConfVO vo = redisCache.getCacheObject(REDIS_SPOT_BEAM_CONF);
        if (vo != null)return vo;
        SpotBeamConf conf = getSpotBeamConfOne();
        if (conf == null)return null;
        vo = this.convertVO(conf);
        redisCache.setCacheObject(REDIS_SPOT_BEAM_CONF,vo);
        return vo;
    }

    @Transactional
    public SpotBeamConfVO saveOrUpdateSpotBeamConf(SpotBeamConf conf){
        if (!saveOrUpdate(conf))return null;
        SpotBeamConfVO vo = this.convertVO(conf);

        SpotBeamConfVO spotBeamConf = this.getSpotBeamConf();
        if (!Objects.equals(spotBeamConf.getSatelliteId(), vo.getSatelliteId())){
            // 卫星切换时下发全球通道控制指令
            ControlChannel controlChannel = new ControlChannel();
            controlChannel.setChannalNo(0);
            controlChannel.setBearType(12);
            controlChannel.setADChannalNo(0);
            controlChannel.setBeamId(0);
            controlChannel.setDaopu(0);
            controlChannel.setFrequency(vo.getGlobalFreq());
            controlChannel.setGain(10);
            controlChannel.setPriority(3);
            producerService.commandControlChannel(controlChannel);
        }

        redisCache.setCacheObject(REDIS_SPOT_BEAM_CONF,vo);
        return vo;
    }

    public Date getUpdateTime(){
        LambdaQueryWrapper<SpotBeamConf> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(SpotBeamConf::getUpdateTime).last(LIMIT_1);
        SpotBeamConf conf = mapper.selectOne(wrapper);
        if (StringUtils.isNull(conf))return null;
        return conf.getUpdateTime();
    }

    public SpotBeamConf getSpotBeamConfOne() {
        try {
            LambdaQueryWrapper<SpotBeamConf> wrapper = new LambdaQueryWrapper<>();
            wrapper.orderByDesc(SpotBeamConf::getUpdateTime).last(LIMIT_1);
            return mapper.selectOne(wrapper);
        }catch (Exception e){
            log.error("SpotBeamConfServiceImpl getSpotBeamConfList Exception",e);
            return null;
        }
    }

    @Override
    public void handleSpotBeamConf(JSONObject jsonObject) {
        List<Integer> narrowSpotBeamId = StringToIntegerList(jsonObject.getString("narrowSpotBeamId"));
        List<Integer> regionalSpotBeamId = StringToIntegerList(jsonObject.getString("regionalSpotBeamId"));
        SpotBeamConfVO vo = getSpotBeamConf();
        if (vo == null)return;
        List<Integer> narrowId = vo.getNarrowSpotBeamId();
        List<Integer> regionalId = vo.getRegionalSpotBeamId();
        if (!checkIntegerList(narrowId,narrowSpotBeamId) || !checkIntegerList(regionalId,regionalSpotBeamId))commandControlSpotBeam();
    }

    @Override
    public void handleSpotBeamControl() {
        String mode = devOpsService.getSpotBeamControlMode();
        if (!SPOT_BEAM_CONTROL_MODE_1.equals(mode))return;
        DeviceLocation location = deviceLocationService.get();
        if (location == null)return;
        SpotBeamConfVO vo = getSpotBeamConf();
        if (vo == null)return;
        List<Integer> narrowId = vo.getNarrowSpotBeamId();
        List<Integer> regionalId = vo.getRegionalSpotBeamId();
        gisService.createSTRtreeBySatelliteId(vo.getSatelliteId());
        SpotBeamControlResult result = gisService.getSpotBeamControlResult(location.getLongitude(),location.getLatitude());
        if (!checkIntegerList(narrowId,result.getNarrowDots()) || !checkIntegerList(regionalId,result.getWideDots())){
            log.warn("触发自动控守vo：{},result:{}",vo,result);
            SpotBeamConf conf = this.getSpotBeamConfOne();
            conf.setNarrowSpotBeamId(IntegerListToString(result.getNarrowDots()));
            conf.setRegionalSpotBeamId(IntegerListToString(result.getWideDots()));
            SpotBeamConfVO nVO = this.saveOrUpdateSpotBeamConf(conf);
            commandControlSpotBeam();
            sendStringMessageAll(sendJsonToString(SPOT_BEAM_CONTROL_TYPE, nVO, null, null), false);
        }
    }

    @Override
    public void commandControlChannel() {
        SpotBeamConfVO vo = getSpotBeamConf();
        if (vo == null)return;
        ControlChannel controlChannel = new ControlChannel();
        controlChannel.setChannalNo(DEFAULT_INTEGER_VALUE);
        controlChannel.setFrequency(vo.getGlobalFreq());
        controlChannel.setDaopu(DEFAULT_INTEGER_VALUE);
        controlChannel.setGain(DEFAULT_GAIN_VALUE);
        controlChannel.setADChannalNo(DEFAULT_INTEGER_VALUE);
        controlChannel.setBeamId(DEFAULT_INTEGER_VALUE);
        controlChannel.setBearType(DEFAULT_BEARTYPE_VALUE);
        controlChannel.setPriority(DEFAULT_PRIORITY_VALUE);
        producerService.commandControlChannel(controlChannel);
    }

    @Override
    public void commandControlSpotBeam() {
        SpotBeamConfVO vo = getSpotBeamConf();
        if (vo == null)return;
        ControlSpotBeam controlSpotBeam = new ControlSpotBeam();
        controlSpotBeam.setRegionalSpotBeamId(vo.getRegionalSpotBeamId());
        controlSpotBeam.setNarrowSpotBeamId(vo.getNarrowSpotBeamId());
        producerService.commandControlSpotBeam(controlSpotBeam);
    }

    public SpotBeamConfVO convertVO(SpotBeamConf conf) {
        if (StringUtils.isNull(conf)) return null;
        SpotBeamConfVO vo = new SpotBeamConfVO();
        BeanUtils.copyProperties(conf,vo);
        SatelliteVO svo = satelliteService.getBySid(conf.getSatelliteId());
        if (StringUtils.isNotNull(svo)){
            vo.setSatelliteName(svo.getSatelliteName());
            vo.setGlobalFreq(svo.getGlobalFreq());
            vo.setSateLocation(svo.getLongitude());
        }
        SpotBeamConfSource source = spotBeamConfSourceService.getSpotBeamConfSourceByType(conf.getSourceType());
        if (source != null)vo.setSourceTypeLabel(source.getLabel());
        vo.setRegionalSpotBeamId(StringToIntegerList(conf.getRegionalSpotBeamId()));
        vo.setNarrowSpotBeamId(StringToIntegerList(conf.getNarrowSpotBeamId()));
        return vo;
    }

}
