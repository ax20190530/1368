package com.hssystem.service.bgan.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hssystem.dto.bgan.SpotBeamInfoDTO;
import com.hssystem.mapper.bgan.RegionalLbandFreqMapper;
import com.hssystem.model.bgan.RegionalLbandFreq;
import com.hssystem.model.bgan.SpotBeamInfo;
import com.hssystem.service.bgan.BearTypeService;
import com.hssystem.service.bgan.RegionalLbandFreqService;
import com.hssystem.service.bgan.SpotBeamInfoService;
import com.hssystem.utils.FastJsonUtil;
import com.hssystem.utils.StringUtils;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

import static com.hssystem.common.constant.SqlConstants.LIMIT_1;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author xxxx
 * @since 2024-02-04
 */
@Service
@Slf4j
public class RegionalLbandFreqServiceImpl extends ServiceImpl<RegionalLbandFreqMapper, RegionalLbandFreq> implements RegionalLbandFreqService {

    @Resource
    RegionalLbandFreqMapper mapper;

    @Resource
    SpotBeamInfoService spotBeamInfoService;

    @Resource
    BearTypeService bearTypeService;

    @Override
    @Transactional
    public List<RegionalLbandFreq> handleStrXml(String xmlString) {
        try {
            JSONObject xmlJson = FastJsonUtil.xmlToFastJson(xmlString);
            if (xmlJson == null) return new ArrayList<>();
            JSONObject LFreqList = xmlJson.getJSONObject("RegionalLFreqList");
            if (LFreqList == null) return new ArrayList<>();
//            List<RegionalLbandFreq> regionalLbandFreqs = new ArrayList<>();
            Set<RegionalLbandFreq> regionalLbandFreqs = new HashSet<>();
//            List<RegionalLbandFreq> reRegionalLbandFreqs = new ArrayList<>();
            Set<RegionalLbandFreq> reRegionalLbandFreqs = new HashSet<>();
//            List<Integer> spotBeamIds = new ArrayList<>();
            Set<Integer> spotBeamIds = new HashSet<>();
            String fileNo = LFreqList.getString("fileNo");
            Date lastTime = LFreqList.getDate("lastTime");
            Integer recFreq = LFreqList.getInteger("recFreq");
            Integer satellitenNo = LFreqList.getInteger("satellitenNo");
            String systemType = LFreqList.getString("systemType");
            JSONArray LFreq = LFreqList.getJSONArray("LFreqInfo");
            for (Object obj : LFreq) {
                JSONObject json = (JSONObject) obj;
                Integer BearType = json.getInteger("BearType");
                Integer FwdFrequency = json.getInteger("FwdFrequency");
                Integer SpotBeamId = json.getInteger("SpotBeamId");
                spotBeamIds.add(SpotBeamId);

                RegionalLbandFreq regionalLbandFreq = new RegionalLbandFreq();
                regionalLbandFreq.setSatelliteId(satellitenNo);
                regionalLbandFreq.setReceiveFreq(recFreq);
                regionalLbandFreq.setSystemType(systemType);
                regionalLbandFreq.setSpotBeamId(SpotBeamId);
                regionalLbandFreq.setForwardFreq(FwdFrequency);
                regionalLbandFreq.setBearType(BearType);
                RegionalLbandFreq exit = isExit(regionalLbandFreq);
                if (StringUtils.isNull(exit)){
                    regionalLbandFreq.setFileNo(fileNo);
                    regionalLbandFreq.setLastTime(lastTime);
                    regionalLbandFreqs.add(regionalLbandFreq);
                } else {
                    exit.setLastTime(lastTime);
                    exit.setFileNo(fileNo);
                    mapper.updateById(exit);
                }
                reRegionalLbandFreqs.add(regionalLbandFreq);
            }
            saveBatch(regionalLbandFreqs);
            BatchInfo batchInfo = new BatchInfo();
            batchInfo.setSatelliteId(satellitenNo);
            batchInfo.setSystemType(systemType);
            batchInfo.setSpotBeamIds(new ArrayList<>(spotBeamIds));
            batchInfo.setRegionalLbandFreqs(new ArrayList<>(reRegionalLbandFreqs));
            batchUpdateInfoFwd(batchInfo);
            return new ArrayList<>(reRegionalLbandFreqs);
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    @Override
    public List<RegionalLbandFreq> getListBySid(Integer sid) {
        Date lastTime = getLastTime(sid);
        if (StringUtils.isNull(lastTime))return new ArrayList<>();
        LambdaQueryWrapper<RegionalLbandFreq> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(RegionalLbandFreq::getLastTime);
        wrapper.eq(RegionalLbandFreq::getLastTime,lastTime);
        wrapper.eq(RegionalLbandFreq::getSatelliteId,sid);
        return mapper.selectList(wrapper);
    }

    public Date getLastTime(Integer sid){
        LambdaQueryWrapper<RegionalLbandFreq> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RegionalLbandFreq::getSatelliteId,sid);
        wrapper.orderByDesc(RegionalLbandFreq::getLastTime).last(LIMIT_1);
        RegionalLbandFreq freq = mapper.selectOne(wrapper);
        if (StringUtils.isNull(freq))return null;
        return freq.getLastTime();
    }

    public RegionalLbandFreq isExit(RegionalLbandFreq freq) {
        LambdaQueryWrapper<RegionalLbandFreq> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(RegionalLbandFreq::getLastTime);
        wrapper.setEntity(freq);
        List<RegionalLbandFreq> list = mapper.selectList(wrapper);
        if (list.size() == 0)return null;
        return list.get(0);
    }

    public void batchUpdateInfoFwd(BatchInfo batchInfo){
        List<SpotBeamInfo> spotBeamInfos = new ArrayList<>();
        List<Integer> ids = batchInfo.getSpotBeamIds().stream().distinct().collect(Collectors.toList());
        Map<Integer,List<RegionalLbandFreq>> maps = new HashMap<>();
        for (RegionalLbandFreq item : batchInfo.getRegionalLbandFreqs()) {
            maps.computeIfAbsent(item.getSpotBeamId(), k -> new ArrayList<>()).add(item);
        }
        for (Integer id : ids) {
            SpotBeamInfoDTO spotBeamInfoDTO = new SpotBeamInfoDTO();
            spotBeamInfoDTO.setSpotBeamId(id);
            spotBeamInfoDTO.setSatelliteId(batchInfo.getSatelliteId());
            spotBeamInfoDTO.setSystemType(batchInfo.getSystemType());
            SpotBeamInfo spotBeamInfo = spotBeamInfoService.getSpotBeamInfo(spotBeamInfoDTO);
            if (StringUtils.isNull(spotBeamInfo))continue;
            List<RegionalLbandFreq> regionalLbandFreqs = maps.get(id);
            if (regionalLbandFreqs.size() == 0)continue;
            spotBeamInfo.setBeamType(bearTypeService.getBeamType(regionalLbandFreqs.get(0).getBearType()));
            List<Integer> freqs = regionalLbandFreqs.stream().map(RegionalLbandFreq::getForwardFreq).collect(Collectors.toList());
            spotBeamInfo.setFwdFreq(JSON.toJSONString(freqs));
            spotBeamInfos.add(spotBeamInfo);
        }
        if (spotBeamInfos.size() > 0)spotBeamInfoService.batchUpdateInfo(spotBeamInfos);
    }

    @Data
    public static class BatchInfo{

        private Integer satelliteId;

        private String systemType;

        List<Integer> spotBeamIds;

        List<RegionalLbandFreq> regionalLbandFreqs;

    }

}
