package com.hssystem.service.bgan.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hssystem.mapper.bgan.AudioMapper;
import com.hssystem.model.bgan.Audio;
import com.hssystem.model.common.LonLat;
import com.hssystem.service.bgan.AudioService;
import com.hssystem.service.bgan.StrictControlService;
import com.hssystem.service.common.GisService;
import com.hssystem.utils.ConvertUtils;
import com.hssystem.utils.FastJsonUtil;
import com.hssystem.utils.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.Objects;

import static com.hssystem.common.constant.Constants.END_TIME;
import static com.hssystem.common.constant.SignalDataConstants.IMEISV;
import static com.hssystem.common.constant.SignalDataConstants.START_TIME;
import static com.hssystem.common.constant.XmlConstants.TEXT;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author xxxx
 * @since 2024-02-03
 */
@Service
@Slf4j
public class AudioServiceImpl extends ServiceImpl<AudioMapper, Audio> implements AudioService {

    @Resource
    AudioMapper mapper;

    @Resource
    GisService gisService;

    @Resource
    StrictControlService controlService;

    @Override
    public Audio handleStrXml(String xmlString, Integer code) {
        if (StringUtils.isNull(code)) return null;
        JSONObject xmlJson = FastJsonUtil.xmlToFastJson(xmlString);
        if (StringUtils.isNull(xmlJson)) return null;
        JSONObject UserDataSet = xmlJson.getJSONObject("UserDataSet");
        if (StringUtils.isNull(UserDataSet))return null;
        return handleAudio(UserDataSet,code);
    }

    @Override
    public Audio handleAudio(JSONObject UserDataSet, Integer code) {
        Integer seriveCode = UserDataSet.getJSONObject("seriveCode").getInteger("#text");
        if (StringUtils.isNull(seriveCode) || !seriveCode.equals(code) || seriveCode != 2)return null;
        Audio audio = new Audio();
        audio.setFileNo(UserDataSet.getJSONObject("fileNo").getString("#text"));
        audio.setSystemType(UserDataSet.getJSONObject("systemType").getString("#text"));
        audio.setSatelliteId(UserDataSet.getJSONObject("satellitenNo").getInteger("#text"));
        audio.setModeNo(UserDataSet.getJSONObject("modemNo").getString("#text"));
        audio.setLDownFreq(UserDataSet.getJSONObject("LDownFrequenceNum").getString("#text"));
        audio.setLUpFreq(UserDataSet.getJSONObject("LUpFrequenceNum").getString("#text"));
        audio.setCDownFreq(UserDataSet.getJSONObject("CDownFrequenceNum").getInteger("#text"));
        audio.setCPolarity(UserDataSet.getJSONObject("CPolarity").getInteger("#text"));
        audio.setRegisterRef(UserDataSet.getJSONObject("regref").getString("#text"));
        audio.setSignalBcnid(UserDataSet.getJSONObject("sigBCnId").getString("#text"));
        audio.setSignalTbcnid(UserDataSet.getJSONObject("sigTBCnId").getString("#text"));
        audio.setUserBcnid(UserDataSet.getJSONObject("userBCnId").getString("#text"));
        audio.setUserTbcnid(UserDataSet.getJSONObject("userTBCnId").getString("#text"));
        audio.setSpotBeamId(UserDataSet.getJSONObject("spotBeamId").getInteger("#text"));
        audio.setServiceType(UserDataSet.getJSONObject("seriveType").getInteger("#text"));
        audio.setServiceCode(UserDataSet.getJSONObject("seriveCode").getInteger("#text"));
        audio.setCallDirection(UserDataSet.getJSONObject("callingDirection").getInteger("#text"));
        audio.setUeClassId(UserDataSet.getJSONObject("ueClass").getInteger("#text"));
        audio.setCipheringFlag(UserDataSet.getJSONObject("cipheringFlag").getInteger("#text"));
        audio.setImsi(UserDataSet.getJSONObject("imsi").getString("#text"));
        audio.setTmsi(UserDataSet.getJSONObject("tmsi").getString("#text"));
        audio.setImei(UserDataSet.getJSONObject("imei").getString("#text"));
        String imeisv = UserDataSet.getJSONObject(IMEISV).getString(TEXT);
        if (StringUtils.isNotNull(imeisv) && StringUtils.isNull(audio.getImsi()))audio.setImsi(imeisv.substring(0,imeisv.length() - 2));
        audio.setImeisv(imeisv);
        audio.setPtmsi(UserDataSet.getJSONObject("ptmsi").getString("#text"));
        audio.setCallerNumber(UserDataSet.getJSONObject("callingNumber").getString("#text"));
        audio.setCalledNumber(UserDataSet.getJSONObject("calledNumber").getString("#text"));
        audio.setPdpAddress(UserDataSet.getJSONObject("PDPAddress").getString("#text"));
        audio.setPdcpHeaderComp(UserDataSet.getJSONObject("PDCPHeaderComp").getInteger("#text"));
        Double longitude = UserDataSet.getJSONObject("longitude").getDouble("#text");
        Double latitude = UserDataSet.getJSONObject("latitude").getDouble("#text");

        if (Objects.isNull(longitude) || Objects.isNull(latitude)){
            LonLat lonLat = gisService.getLonLatBySpotBeamIdAndSatelliteId(audio.getSatelliteId(), audio.getSpotBeamId());
            if (Objects.nonNull(lonLat)){
                longitude = lonLat.getLongitude();
                latitude = lonLat.getLatitude();
            }
        }

        audio.setLongitude(longitude);
        audio.setLatitude(latitude);

        audio.setImportanceLevel(controlService.verifyControl(audio.getImsi(),audio.getImei(),audio.getCallerNumber(),audio.getCalledNumber()));

        audio.setStartTime(ConvertUtils.StringToLocalDateTime(UserDataSet.getJSONObject(START_TIME).getString(TEXT)));
        audio.setEndTime(ConvertUtils.StringToLocalDateTime(UserDataSet.getJSONObject(END_TIME).getString(TEXT)));
        audio.setFileType(UserDataSet.getJSONObject("fileType").getInteger("#text"));
        audio.setCallEndWay(UserDataSet.getJSONObject("callEndWay").getString("#text"));
        audio.setFwdFilePath(UserDataSet.getJSONObject("fwdFilePath").getString("#text"));
        audio.setRetFilePath(UserDataSet.getJSONObject("retFilePath").getString("#text"));
        return insert(audio);
    }

    public Audio insert(Audio audio){
        try {
            mapper.insert(audio);
            return audio;
        }catch (Exception e){
            log.error("AudioServiceImpl insert audio: {} || AudioServiceImpl insert Audio Exception :{}",audio, e);
            return null;
        }
    }

}
