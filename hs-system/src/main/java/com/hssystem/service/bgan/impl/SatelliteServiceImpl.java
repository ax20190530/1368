package com.hssystem.service.bgan.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.dynamic.datasource.annotation.DSTransactional;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hssystem.common.constant.DataSourceConstants;
import com.hssystem.common.redis.RedisCache;
import com.hssystem.dto.bgan.LocationDTO;
import com.hssystem.dto.bgan.SatelliteDTO;
import com.hssystem.dto.bgan.SpotBeamInfoDTO;
import com.hssystem.mapper.bgan.SatelliteMapper;
import com.hssystem.model.bgan.BearType;
import com.hssystem.model.bgan.DeviceLocation;
import com.hssystem.model.bgan.Satellite;
import com.hssystem.model.common.AzimuthElevation;
import com.hssystem.service.bgan.*;
import com.hssystem.utils.FastJsonUtil;
import com.hssystem.utils.GisUtils;
import com.hssystem.utils.StringUtils;
import com.hssystem.vo.bgan.BearTypeVO;
import com.hssystem.vo.bgan.SatelliteVO;
import com.hssystem.vo.bgan.SpotBeamConfVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import static com.hssystem.common.constant.RedisConstants.REDIS_SATELLITE_LIST;
import static com.hssystem.common.constant.SqlConstants.LIMIT_1;
import static com.hssystem.utils.ConvertUtils.locationToLongitude;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author xxxx
 * @since 2024-01-19
 */
@Service
@Slf4j
public class SatelliteServiceImpl extends ServiceImpl<SatelliteMapper, Satellite> implements SatelliteService {

    @Resource
    SatelliteMapper mapper;

    @Resource
    SatelliteInfoService satelliteInfoService;

    @Resource
    SpotBeamConfService spotBeamConfService;

    @Resource
    SpotBeamInfoService spotBeamInfoService;

    @Resource
    DeviceLocationService deviceLocationService;

    @Resource
    RedisCache redisCache;

    @Override
    @Transactional
    public List<SatelliteVO> handleStrXml(String xmlString) {
        try {
            JSONObject xmlJson = FastJsonUtil.xmlToFastJson(xmlString);
            if (xmlJson == null) return new ArrayList<>();
            JSONObject satelliteMap = xmlJson.getJSONObject("SatelliteLocationMap");
            if (satelliteMap == null) return new ArrayList<>();
            List<Satellite> satellites = new ArrayList<>();
            List<Satellite> reSatellites = new ArrayList<>();
            String fileNo = satelliteMap.getString("fileNo");
            Date lastTime = satelliteMap.getDate("lastTime");
            Integer recFreq = satelliteMap.getInteger("recFreq");
            Integer satellitenNo = satelliteMap.getInteger("satellitenNo");
            String systemType = satelliteMap.getString("systemType");
            JSONArray locationInfo = satelliteMap.getJSONArray("SatelliteLocationInfo");
            for (Object obj : locationInfo) {
                JSONObject json = (JSONObject) obj;
                Integer alternateFreq = json.getInteger("AlternateFreq");
                Integer PrimaryFreq = json.getInteger("PrimaryFreq");
                Integer SatelliteId = json.getInteger("SatelliteId");
                String SatelliteLocation = json.getString("SatelliteLocation");
                SpotBeamInfoDTO spotBeamInfoDTO = new SpotBeamInfoDTO();
                spotBeamInfoDTO.setSystemType(systemType);
                spotBeamInfoDTO.setSatelliteId(SatelliteId);
                spotBeamInfoDTO.setGenerateNum(255);
                spotBeamInfoService.generateListBySid(spotBeamInfoDTO);
                Satellite satellite = new Satellite();
                satellite.setSatelliteId(SatelliteId);
                satellite.setSrcSatelliteId(satellitenNo);
                satellite.setReceiveFreq(recFreq);
                satellite.setLocation(SatelliteLocation);
                satellite.setSystemType(systemType);
                satellite.setPrimaryFreq(PrimaryFreq);
                satellite.setAlternateFreq(alternateFreq);
                Satellite exit = isExit(satellite);
                if (StringUtils.isNull(exit)){
                    satellite.setFileNo(fileNo);
                    satellite.setLastTime(lastTime);
                    satellites.add(satellite);
                } else {
                    exit.setLastTime(lastTime);
                    exit.setFileNo(fileNo);
                    mapper.updateById(exit);
                }
                reSatellites.add(satellite);
            }
            saveBatch(satellites);
            redisCache.deleteObject(REDIS_SATELLITE_LIST);
            //去掉重复的数据
            reSatellites = reSatellites.stream().collect(Collectors.collectingAndThen(Collectors.toMap(Satellite::getSatelliteId, satellite -> satellite,(existing,replacement) -> replacement),
                    map -> new ArrayList<>(map.values())));
            DeviceLocation location = deviceLocationService.get();
            LocationDTO dto = new LocationDTO();
            BeanUtils.copyProperties(location,dto);
            List<SatelliteVO> vos = reSatellites.stream().distinct().map((Satellite s) -> convertVO(s,dto)).collect(Collectors.toList());
            redisCache.setCacheList(REDIS_SATELLITE_LIST,vos);
            return vos;
        } catch (Exception e) {
            log.error("SatelliteServiceImpl handleStrXml Exception", e);
            return new ArrayList<>();
        }
    }

    @Override
    public List<SatelliteVO> getListVO(){
        List<SatelliteVO> vos = redisCache.getCacheList(REDIS_SATELLITE_LIST);
        if (vos.size() != 0){
            if (vos.size() <= 5)return vos;
            else {
                ArrayList<SatelliteVO> nVos = vos.stream().collect(Collectors.collectingAndThen(Collectors.toMap(SatelliteVO::getSatelliteId, satellite -> satellite, (existing, replacement) -> replacement),
                        map -> new ArrayList<>(map.values())));
                redisCache.deleteObject(REDIS_SATELLITE_LIST);
                redisCache.setCacheList(REDIS_SATELLITE_LIST,nVos);
                return nVos;
            }
        }
        List<Satellite> list = this.getList();
        if (list.size() == 0)return vos;
        DeviceLocation location = deviceLocationService.get();
        LocationDTO dto = new LocationDTO();
        BeanUtils.copyProperties(location,dto);
        vos = list.stream().map((Satellite s) -> convertVO(s,dto)).collect(Collectors.toList());
        redisCache.setCacheList(REDIS_SATELLITE_LIST,vos);
        return vos;
    }

    @Override
    public List<SatelliteVO> getListByLocation(LocationDTO dto) {
        List<Satellite> list = getList();
        if (list.size() == 0)return null;
        return list.stream().map((Satellite s) -> convertVO(s,dto)).collect(Collectors.toList());
    }

    @Override
    public SatelliteVO getBySid(Integer sid) {
        if (StringUtils.isNull(sid))return null;
        List<SatelliteVO> list = getListVO();
        return list.stream().filter(vo->sid.equals(vo.getSatelliteId())).findFirst().orElse(null);
    }

    @Override
    public Integer getGlobalFreqById(Integer sid) {
        SatelliteVO vo = getBySid(sid);
        if (StringUtils.isNull(sid))return null;
        return vo.getGlobalFreq();
    }

    public List<Satellite> getList(){
        Date lastTime = getLastTime();
        if (StringUtils.isNull(lastTime))return new ArrayList<>();
        LambdaQueryWrapper<Satellite> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(Satellite::getSatelliteId);
        wrapper.eq(Satellite::getLastTime,lastTime);
        return mapper.selectList(wrapper);
    }

    public Date getLastTime(){
        LambdaQueryWrapper<Satellite> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Satellite::getLastTime).last(LIMIT_1);
        Satellite satellite = mapper.selectOne(wrapper);
        if (StringUtils.isNull(satellite))return null;
        return satellite.getLastTime();
    }

    public Satellite isExit(Satellite satellite){
        try {
            LambdaQueryWrapper<Satellite> wrapper = new LambdaQueryWrapper<>();
            wrapper.orderByDesc(Satellite::getLastTime);
            wrapper.setEntity(satellite);
            List<Satellite> satellites = mapper.selectList(wrapper);
            if (satellites.size() == 0)return null;
            return satellites.get(0);
        }catch (Exception e){
            log.error("SatelliteServiceImpl isExit Exception", e);
            return null;
        }

    }

    public Integer handleGlobalFreq(Satellite satellite){
        if (satellite == null)return null;
        if (StringUtils.isNotNull(satellite.getPrimaryFreq()))return satellite.getPrimaryFreq();
        if (StringUtils.isNotNull(satellite.getAlternateFreq()))return satellite.getAlternateFreq();
        if (StringUtils.isNotNull(satellite.getReceiveFreq()))return satellite.getReceiveFreq();
        return null;
    }

    public SatelliteVO convertVO(Satellite satellite,LocationDTO dto){
        if (StringUtils.isNull(satellite))return null;
        SatelliteVO vo = new SatelliteVO();
        BeanUtils.copyProperties(satellite,vo);
        vo.setSatelliteName(satelliteInfoService.getName(satellite.getSatelliteId()));
        vo.setSrcSatelliteName(satelliteInfoService.getName(satellite.getSrcSatelliteId()));
        vo.setLongitude(locationToLongitude(satellite.getLocation()));
        vo.setGlobalFreq(handleGlobalFreq(satellite));
        if (StringUtils.isNotNull(dto)){
            AzimuthElevation azimuthElevation = GisUtils.calculateAZ(vo.getLongitude(),0D ,35786D,dto.getLongitude(),dto.getLatitude(),dto.getAltitude());
            vo.setBearing(azimuthElevation.getBearing());
            vo.setElevation(azimuthElevation.getElevation());
        }
        return vo;
    }
}
