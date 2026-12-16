package com.hssystem.service.bgan.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hssystem.dto.bgan.SpotBeamInfoDTO;
import com.hssystem.dto.bgan.SpotBeamMapDTO;
import com.hssystem.mapper.bgan.SpotBeamMapMapper;
import com.hssystem.model.bgan.SpotBeamInfo;
import com.hssystem.model.bgan.SpotBeamMap;
import com.hssystem.service.bgan.SpotBeamInfoService;
import com.hssystem.service.bgan.SpotBeamMapService;
import com.hssystem.utils.FastJsonUtil;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;


/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author xxxx
 * @since 2024-01-22
 */
@Service
@Slf4j
public class SpotBeamMapServiceImpl extends ServiceImpl<SpotBeamMapMapper, SpotBeamMap> implements SpotBeamMapService {

    @Resource
    SpotBeamMapMapper mapper;

    @Resource
    SpotBeamInfoService spotBeamInfoService;

    public List<SpotBeamMap> handleStrXml(String xmlString) {
        try {
            if (xmlString == null)return new ArrayList<>();
            JSONObject xmlJson = FastJsonUtil.xmlToFastJson(xmlString);
            if (xmlJson == null) return new ArrayList<>();
            JSONObject SpotBeamMap = null;
            JSONObject spotBeamMapGlobal = xmlJson.getJSONObject("SpotBeamMapGlobal");
            JSONObject spotBeamMapRegional = xmlJson.getJSONObject("SpotBeamMapRegional");
            if (spotBeamMapGlobal != null) SpotBeamMap = spotBeamMapGlobal;
            if (spotBeamMapRegional != null) SpotBeamMap = spotBeamMapRegional;
            if (SpotBeamMap == null) return new ArrayList<>();
            List<SpotBeamMap> spotBeamMaps = new ArrayList<>();
            List<SpotBeamMap> reSpotBeamMaps = new ArrayList<>();
            List<Integer> spotBeamIds = new ArrayList<>();
            Date createTime = new Date();
            Date lastTime = SpotBeamMap.getDate("lastTime");
            Integer SatBeamType = SpotBeamMap.getInteger("SatBeamType");
            Integer SpotBeamMapVersion = SpotBeamMap.getInteger("SpotBeamMapVersion");
            String fileNo = SpotBeamMap.getString("fileNo");
            String systemType = SpotBeamMap.getString("systemType");
            Integer recFreq = SpotBeamMap.getInteger("recFreq");
            Integer SpotBeamNum = SpotBeamMap.getInteger("SpotBeamNum");
            Integer satellitenNo = SpotBeamMap.getInteger("satellitenNo");
            Integer recSpotBeamId = SpotBeamMap.getInteger("recSpotBeamId");
            List<Object> spotBeamInfo = SpotBeamMap.getJSONArray("SpotBeamInfo");
            for (Object objs : spotBeamInfo) {
                JSONObject jsons = (JSONObject) objs;
                Integer pointsNum = jsons.getInteger("pointsNum");
                Integer spotBeamId = jsons.getInteger("spotBeamId");
                JSONArray pointsList = jsons.getJSONArray("pointsList");
                spotBeamIds.add(spotBeamId);
                for (Object obj : pointsList) {
                    JSONObject json = (JSONObject) obj;
                    Integer lon = json.getInteger("lon");
                    Integer lat = json.getInteger("lat");
                    Integer pointNo = json.getInteger("pointNo");
                    SpotBeamMap spotBeamMap = new SpotBeamMap();
                    spotBeamMap.setRecSpotBeamId(recSpotBeamId);
                    spotBeamMap.setSatelliteId(satellitenNo);
                    spotBeamMap.setSystemType(systemType);
                    spotBeamMap.setReceiveReq(recFreq);
                    spotBeamMap.setBeamType(SatBeamType);
                    spotBeamMap.setSpotBeamMapVersion(SpotBeamMapVersion);
                    spotBeamMap.setSpotBeamNum(SpotBeamNum);
                    spotBeamMap.setPointsNum(pointsNum);
                    spotBeamMap.setSpotBeamId(spotBeamId);
                    spotBeamMap.setLat(lon);
                    spotBeamMap.setLon(lat);
                    spotBeamMap.setPointNo(pointNo);
                    SpotBeamMap exit = isExit(spotBeamMap);
                    if (exit == null){
                        spotBeamMap.setFileNo(fileNo);
                        spotBeamMap.setLastTime(lastTime);
                        spotBeamMaps.add(spotBeamMap);
                    } else {
                        exit.setLastTime(lastTime);
                        exit.setFileNo(fileNo);
                        mapper.updateById(exit);
                    }
                    reSpotBeamMaps.add(spotBeamMap);
                }
            }
            saveBatch(spotBeamMaps);
            BatchInfo batchInfo = new BatchInfo();
            batchInfo.setSatelliteId(satellitenNo);
            batchInfo.setSystemType(systemType);
            batchInfo.setSpotBeamMapVersion(SpotBeamMapVersion);
            batchInfo.setSpotBeamIds(spotBeamIds);
            batchInfo.setSpotBeamMaps(reSpotBeamMaps);
            batchUpdateInfoMap(batchInfo);
            return reSpotBeamMaps;
        } catch (Exception e) {
            log.error("SpotBeamMapServiceImpl handleStrXml Exception", e);
            return new ArrayList<>();
        }
    }

    @Override
    public List<SpotBeamMap> getSpotBeamMapByType(SpotBeamMapDTO spotBeamMapDTO) {
        try {
            List<SpotBeamMap> spotBeamMaps = getSpotBeamMapList(spotBeamMapDTO);
            if (spotBeamMaps.size() == 0) return spotBeamMaps;
            spotBeamMapDTO.setLastTime(spotBeamMaps.get(0).getLastTime());
            return getSpotBeamMapList(spotBeamMapDTO).stream().distinct().collect(Collectors.toList());
        }catch (Exception e){
            log.error("SpotBeamMapServiceImpl getSpotBeamMapByType Exception", e);
            return new ArrayList<>();
        }

    }

    @Override
    public List<SpotBeamMap> getAllSpotBeamMap(SpotBeamMapDTO spotBeamMapDTO) {
        ArrayList<SpotBeamMap> spotBeamMaps = new ArrayList<>();
        List<Integer> spotBeamIdList = spotBeamMapDTO.getSpotBeamIdList();
        for (Integer spotBeamId : spotBeamIdList) {
            spotBeamMapDTO.setSpotBeamId(spotBeamId);
            List<SpotBeamMap> maps = getSpotBeamMapList(spotBeamMapDTO);
            if (maps.size() != 0) {
                spotBeamMapDTO.setLastTime(maps.get(0).getLastTime());
                spotBeamMaps.addAll(getSpotBeamMapList(spotBeamMapDTO));
            }
        }
        return spotBeamMaps;
    }

    public List<SpotBeamMap> getSpotBeamMapList(SpotBeamMapDTO spotBeamMapDTO) {
        try {
            LambdaQueryWrapper<SpotBeamMap> wrapper = new LambdaQueryWrapper<>();
            wrapper.orderByDesc(SpotBeamMap::getLastTime);
            wrapper.eq(SpotBeamMap::getSatelliteId,spotBeamMapDTO.getSatelliteId());
            wrapper.eq(SpotBeamMap::getBeamType,spotBeamMapDTO.getBeamType());
            if (spotBeamMapDTO.getBeamType() == 2)wrapper.eq(SpotBeamMap::getRecSpotBeamId,spotBeamMapDTO.getSpotBeamId());
            if (spotBeamMapDTO.getLastTime() != null)wrapper.eq(SpotBeamMap::getLastTime,spotBeamMapDTO.getLastTime());
            return mapper.selectList(wrapper);
        }catch (Exception e){
            log.error("SpotBeamMapServiceImpl getSpotBeamMapList Exception", e);
            return new ArrayList<>();
        }
    }

    public SpotBeamMap isExit(SpotBeamMap spotBeamMap) {
        LambdaQueryWrapper<SpotBeamMap> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(SpotBeamMap::getLastTime);
        wrapper.setEntity(spotBeamMap);
        List<SpotBeamMap> spotBeamMaps = mapper.selectList(wrapper);
        if (spotBeamMaps.size() == 0)return null;
        return spotBeamMaps.get(0);
    }

    public void batchUpdateInfoMap(BatchInfo batchInfo){
        List<SpotBeamInfo> spotBeamInfos = new ArrayList<>();
        List<Integer> ids = batchInfo.getSpotBeamIds().stream().distinct().collect(Collectors.toList());
        Map<Integer,List<List<Integer>>> maps = new HashMap<>();
        for (SpotBeamMap item : batchInfo.getSpotBeamMaps()) {
            List<Integer> lonLats = new ArrayList<>();
            lonLats.add(item.getLon());
            lonLats.add(item.getLat());
            maps.computeIfAbsent(item.getSpotBeamId(), k -> new ArrayList<>()).add(lonLats);
        }
        for (Integer id : ids) {
            SpotBeamInfoDTO spotBeamInfoDTO = new SpotBeamInfoDTO();
            spotBeamInfoDTO.setSpotBeamId(id);
            spotBeamInfoDTO.setSatelliteId(batchInfo.getSatelliteId());
            spotBeamInfoDTO.setSystemType(batchInfo.getSystemType());
            spotBeamInfoDTO.setSpotBeamMapVersion(batchInfo.getSpotBeamMapVersion());
            SpotBeamInfo spotBeamInfo = spotBeamInfoService.getSpotBeamInfo(spotBeamInfoDTO);
            if (spotBeamInfo == null)continue;
            List<List<Integer>> lonLats = maps.get(id);
            if (lonLats.size() == 0)continue;
            spotBeamInfo.setPosition(JSON.toJSONString(lonLats));
            spotBeamInfo.setUpdateTime(new Date());
            spotBeamInfos.add(spotBeamInfo);
        }
        if (spotBeamInfos.size() > 0)spotBeamInfoService.batchUpdateInfo(spotBeamInfos);
    }

    @Data
    public static class BatchInfo{

        private Integer satelliteId;

        private String systemType;

        private Integer spotBeamMapVersion;

        List<Integer> spotBeamIds;

        List<SpotBeamMap> spotBeamMaps;

    }
}
