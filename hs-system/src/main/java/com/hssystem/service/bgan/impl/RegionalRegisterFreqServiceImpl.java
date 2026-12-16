package com.hssystem.service.bgan.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.dynamic.datasource.annotation.DSTransactional;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hssystem.common.constant.DataSourceConstants;
import com.hssystem.dto.bgan.RegionalRegisterFreqDTO;
import com.hssystem.dto.bgan.SpotBeamInfoDTO;
import com.hssystem.mapper.bgan.RegionalRegisterFreqMapper;
import com.hssystem.model.bgan.RegionalRegisterFreq;
import com.hssystem.model.bgan.SpotBeamInfo;
import com.hssystem.service.bgan.RegionalRegisterFreqService;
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
 * 服务实现类
 * </p>
 *
 * @author xxxx
 * @since 2024-02-04
 */
@Service
@Slf4j
public class RegionalRegisterFreqServiceImpl extends ServiceImpl<RegionalRegisterFreqMapper, RegionalRegisterFreq> implements RegionalRegisterFreqService {

    @Resource
    RegionalRegisterFreqMapper mapper;

    @Resource
    SpotBeamInfoService spotBeamInfoService;

    @Override
    @Transactional
    public List<RegionalRegisterFreq> handleStrXml(String xmlString) {
        try {
            JSONObject xmlJson = FastJsonUtil.xmlToFastJson(xmlString);
            if (StringUtils.isNull(xmlJson)) return new ArrayList<>();
            JSONObject RegFreqList = xmlJson.getJSONObject("RegionalRegFreqListSet");
            if (StringUtils.isNull(RegFreqList)) return new ArrayList<>();
            List<RegionalRegisterFreq> regionalRegisterFreqs = new ArrayList<>();
            List<RegionalRegisterFreq> reRegionalRegisterFreqs = new ArrayList<>();
            List<Integer> spotBeamIds = new ArrayList<>();
            String fileNo = RegFreqList.getString("fileNo");
            Date lastTime = RegFreqList.getDate("lastTime");
            Integer satellitenNo = RegFreqList.getInteger("satellitenNo");
            String systemType = RegFreqList.getString("systemType");
            Object regFreq = RegFreqList.get("RegFreqInfo");
            if (regFreq instanceof JSONArray){
                for (Object obj : (JSONArray)regFreq) {
                    JSONObject json = (JSONObject) obj;
                    Integer BearType = json.getInteger("BearType");
                    Integer ReturnRegFrequency = json.getInteger("ReturnRegFrequency");
                    Integer SpotBeamId = json.getInteger("SpotBeamId");
                    Integer recFreq = json.getInteger("recFreq");
                    spotBeamIds.add(SpotBeamId);
                    RegionalRegisterFreq regionalRegisterFreq = new RegionalRegisterFreq();
                    regionalRegisterFreq.setSatelliteId(satellitenNo);
                    regionalRegisterFreq.setSystemType(systemType);
                    regionalRegisterFreq.setReceiveFreq(recFreq);
                    regionalRegisterFreq.setSpotBeamId(SpotBeamId);
                    regionalRegisterFreq.setReturnRegisterFreq(ReturnRegFrequency);
                    regionalRegisterFreq.setReturnBearType(BearType);
                    RegionalRegisterFreq exit = isExit(regionalRegisterFreq);
                    if (StringUtils.isNull(exit)) {
                        regionalRegisterFreq.setFileNo(fileNo);
                        regionalRegisterFreq.setLastTime(lastTime);
                        regionalRegisterFreqs.add(regionalRegisterFreq);
                    } else {
                        exit.setLastTime(lastTime);
                        exit.setFileNo(fileNo);
                        mapper.updateById(exit);
                    }
                    reRegionalRegisterFreqs.add(regionalRegisterFreq);
                }
            }else {
                JSONObject json = (JSONObject) regFreq;
                Integer BearType = json.getInteger("BearType");
                Integer ReturnRegFrequency = json.getInteger("ReturnRegFrequency");
                Integer SpotBeamId = json.getInteger("SpotBeamId");
                Integer recFreq = json.getInteger("recFreq");
                spotBeamIds.add(SpotBeamId);
                RegionalRegisterFreq regionalRegisterFreq = new RegionalRegisterFreq();
                regionalRegisterFreq.setSatelliteId(satellitenNo);
                regionalRegisterFreq.setSystemType(systemType);
                regionalRegisterFreq.setReceiveFreq(recFreq);
                regionalRegisterFreq.setSpotBeamId(SpotBeamId);
                regionalRegisterFreq.setReturnRegisterFreq(ReturnRegFrequency);
                regionalRegisterFreq.setReturnBearType(BearType);
                RegionalRegisterFreq exit = isExit(regionalRegisterFreq);
                if (StringUtils.isNull(exit)) {
                    regionalRegisterFreq.setFileNo(fileNo);
                    regionalRegisterFreq.setLastTime(lastTime);
                    regionalRegisterFreqs.add(regionalRegisterFreq);
                } else {
                    exit.setLastTime(lastTime);
                    exit.setFileNo(fileNo);
                    mapper.updateById(exit);
                }
                reRegionalRegisterFreqs.add(regionalRegisterFreq);
            }

            saveBatch(regionalRegisterFreqs);
            BatchInfo batchInfo = new BatchInfo();
            batchInfo.setSatelliteId(satellitenNo);
            batchInfo.setSystemType(systemType);
            batchInfo.setSpotBeamIds(spotBeamIds);
            batchInfo.setRegionalRegisterFreq(reRegionalRegisterFreqs);
            batchUpdateInfoFwd(batchInfo);
            return reRegionalRegisterFreqs;
        } catch (Exception e) {
            log.error("RegionalRegisterFreq handleStrXml Exception:{},xmlString:{}",e,xmlString);
            return new ArrayList<>();
        }
    }


//    @Override
//    public RegionalRegisterFreq getBySid(RegionalRegisterFreqDTO dto) {
//        LambdaQueryWrapper<RegionalRegisterFreq> wrapper = new LambdaQueryWrapper<>();
//        wrapper.orderByDesc(RegionalRegisterFreq::getLastTime);
//        wrapper.eq(RegionalRegisterFreq::getSatelliteId,dto.getSatelliteId());
//        wrapper.eq(RegionalRegisterFreq::getSpotBeamId,dto.getSpotBeamId());
//        wrapper.eq(RegionalRegisterFreq::getLastTime,);
//        return mapper.selectOne(wrapper);
//    }

//    @Override
//    public List<RegionalRegisterFreq> getAllRegionalFreqByList(RegionalRegisterFreqDTO regionalRegisterFreqDTO) {
//        ArrayList<RegionalRegisterFreq> regionalRegisterFreqs = new ArrayList<>();
//        List<Integer> spotBeamIdList = regionalRegisterFreqDTO.getSpotBeamIdList();
//        for (Integer sid : spotBeamIdList) {
//            regionalRegisterFreqDTO.setSpotBeamId(sid);
//            List<RegionalRegisterFreq> freqs = getRegionalFreqList(regionalRegisterFreqDTO);
//            if (freqs.size() != 0) regionalRegisterFreqs.add(freqs.get(0));
//        }
//        return regionalRegisterFreqs;
//    }

    public RegionalRegisterFreq isExit(RegionalRegisterFreq freq) {
        LambdaQueryWrapper<RegionalRegisterFreq> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(RegionalRegisterFreq::getLastTime);
        wrapper.setEntity(freq).last(LIMIT_1);
        return mapper.selectOne(wrapper);
    }

    public void batchUpdateInfoFwd(BatchInfo batchInfo){
        try {
            List<SpotBeamInfo> spotBeamInfos = new ArrayList<>();
            List<Integer> ids = batchInfo.getSpotBeamIds().stream().distinct().collect(Collectors.toList());
            Map<Integer,List<RegionalRegisterFreq>> maps = new HashMap<>();
            for (RegionalRegisterFreq item : batchInfo.getRegionalRegisterFreq()) {
                maps.computeIfAbsent(item.getSpotBeamId(), k -> new ArrayList<>()).add(item);
            }
            for (Integer id : ids) {
                SpotBeamInfoDTO spotBeamInfoDTO = new SpotBeamInfoDTO();
                spotBeamInfoDTO.setSpotBeamId(id);
                spotBeamInfoDTO.setSatelliteId(batchInfo.getSatelliteId());
                spotBeamInfoDTO.setSystemType(batchInfo.getSystemType());
                SpotBeamInfo spotBeamInfo = spotBeamInfoService.getSpotBeamInfo(spotBeamInfoDTO);
                if (spotBeamInfo == null)continue;
                List<RegionalRegisterFreq> freqs = maps.get(id);
                if (freqs.size() == 0)continue;
                Map<String,List<Integer>> retFreqMap = new HashMap<>();
                for (RegionalRegisterFreq item : freqs) {
                    retFreqMap.computeIfAbsent(item.getReceiveFreq().toString(), k -> new ArrayList<>()).add(item.getReturnRegisterFreq());
                }
                List<Map.Entry<String,List<Integer>>> retFreq = new ArrayList<>(retFreqMap.entrySet());
                spotBeamInfo.setRetFreq(JSON.toJSONString(retFreq));
                spotBeamInfos.add(spotBeamInfo);
            }
            if (spotBeamInfos.size() > 0)spotBeamInfoService.batchUpdateInfo(spotBeamInfos);
        }catch (Exception e){
            log.error("RegionalRegisterFreq BatchUpdateInfoFwd Exception",e);
        }
    }

    @Data
    public static class BatchInfo{

        private Integer satelliteId;

        private String systemType;

        List<Integer> spotBeamIds;

        List<RegionalRegisterFreq> regionalRegisterFreq;

    }

}
