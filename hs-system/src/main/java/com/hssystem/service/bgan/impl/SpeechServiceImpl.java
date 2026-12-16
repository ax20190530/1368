package com.hssystem.service.bgan.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hssystem.model.bgan.Speech;
import com.hssystem.mapper.bgan.SpeechMapper;
import com.hssystem.model.bgan.Speech;
import com.hssystem.model.common.LonLat;
import com.hssystem.service.bgan.SpeechService;
import com.hssystem.service.bgan.StrictControlService;
import com.hssystem.service.common.GisService;
import com.hssystem.utils.ConvertUtils;
import com.hssystem.utils.FastJsonUtil;
import com.hssystem.utils.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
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
public class SpeechServiceImpl extends ServiceImpl<SpeechMapper, Speech> implements SpeechService {

    @Resource
    SpeechMapper mapper;

    @Resource
    GisService gisService;

    @Resource
    StrictControlService controlService;

    public Speech handleStrXml(String xmlString, Integer code) {
        JSONObject xmlJson = FastJsonUtil.xmlToFastJson(xmlString);
        if (StringUtils.isNull(xmlJson)) return null;
        JSONObject UserDataSet = xmlJson.getJSONObject("UserDataSet");
        if (StringUtils.isNull(UserDataSet)) return null;
        return insertSpeech(UserDataSet, code);
    }

    public Speech insertSpeech(JSONObject UserDataSet, Integer code) {
        Integer seriveCode = UserDataSet.getJSONObject("seriveCode").getInteger("#text");
        if (StringUtils.isNull(seriveCode) || !seriveCode.equals(code) || seriveCode != 1)return null;
        Speech speech = new Speech();
        speech.setFileNo(UserDataSet.getJSONObject("fileNo").getString("#text"));
        speech.setSystemType(UserDataSet.getJSONObject("systemType").getString("#text"));
        speech.setSatelliteId(UserDataSet.getJSONObject("satellitenNo").getInteger("#text"));
        speech.setModeNo(UserDataSet.getJSONObject("modemNo").getString("#text"));
        speech.setLDownFreq(UserDataSet.getJSONObject("LDownFrequenceNum").getString("#text"));
        speech.setLUpFreq(UserDataSet.getJSONObject("LUpFrequenceNum").getString("#text"));
        speech.setCDownFreq(UserDataSet.getJSONObject("CDownFrequenceNum").getInteger("#text"));
        speech.setCPolarity(UserDataSet.getJSONObject("CPolarity").getInteger("#text"));
        speech.setRegisterRef(UserDataSet.getJSONObject("regref").getString("#text"));
        speech.setSignalBcnid(UserDataSet.getJSONObject("sigBCnId").getString("#text"));
        speech.setSignalTbcnid(UserDataSet.getJSONObject("sigTBCnId").getString("#text"));
        speech.setUserBcnid(UserDataSet.getJSONObject("userBCnId").getString("#text"));
        speech.setUserTbcnid(UserDataSet.getJSONObject("userTBCnId").getString("#text"));
        speech.setSpotBeamId(UserDataSet.getJSONObject("spotBeamId").getInteger("#text"));
        speech.setServiceType(UserDataSet.getJSONObject("seriveType").getInteger("#text"));
        speech.setServiceCode(UserDataSet.getJSONObject("seriveCode").getInteger("#text"));
        speech.setCallDirection(UserDataSet.getJSONObject("callingDirection").getInteger("#text"));
        speech.setUeClassId(UserDataSet.getJSONObject("ueClass").getInteger("#text"));
        speech.setCipheringFlag(UserDataSet.getJSONObject("cipheringFlag").getInteger("#text"));
        speech.setImsi(UserDataSet.getJSONObject("imsi").getString("#text"));
        speech.setTmsi(UserDataSet.getJSONObject("tmsi").getString("#text"));
        speech.setImei(UserDataSet.getJSONObject("imei").getString("#text"));
        String imeisv = UserDataSet.getJSONObject(IMEISV).getString(TEXT);
        if (StringUtils.isNotNull(imeisv) && StringUtils.isNull(speech.getImsi()))speech.setImsi(imeisv.substring(0,imeisv.length() - 2));
        speech.setImeisv(imeisv);
        speech.setPtmsi(UserDataSet.getJSONObject("ptmsi").getString("#text"));
        speech.setCallerNumber(UserDataSet.getJSONObject("callingNumber").getString("#text"));
        speech.setCalledNumber(UserDataSet.getJSONObject("calledNumber").getString("#text"));
        speech.setPdpAddress(UserDataSet.getJSONObject("PDPAddress").getString("#text"));
        speech.setPdcpHeaderComp(UserDataSet.getJSONObject("PDCPHeaderComp").getInteger("#text"));
        Double longitude = UserDataSet.getJSONObject("longitude").getDouble("#text");
        Double latitude = UserDataSet.getJSONObject("latitude").getDouble("#text");

        if (Objects.isNull(longitude) || Objects.isNull(latitude)){
            LonLat lonLat = gisService.getLonLatBySpotBeamIdAndSatelliteId(speech.getSatelliteId(), speech.getSpotBeamId());
            if (Objects.nonNull(lonLat)){
                longitude = lonLat.getLongitude();
                latitude = lonLat.getLatitude();
            }
        }

        speech.setLongitude(longitude);
        speech.setLatitude(latitude);

        speech.setImportanceLevel(controlService.verifyControl(speech.getImsi(),speech.getImei(),speech.getCallerNumber(),speech.getCalledNumber()));

        speech.setStartTime(ConvertUtils.StringToLocalDateTime(UserDataSet.getJSONObject(START_TIME).getString(TEXT)));
        speech.setEndTime(ConvertUtils.StringToLocalDateTime(UserDataSet.getJSONObject(END_TIME).getString(TEXT)));
        speech.setFileType(UserDataSet.getJSONObject("fileType").getInteger("#text"));
        speech.setCallEndWay(UserDataSet.getJSONObject("callEndWay").getString("#text"));
        speech.setFwdFilePath(UserDataSet.getJSONObject("fwdFilePath").getString("#text"));
        speech.setRetFilePath(UserDataSet.getJSONObject("retFilePath").getString("#text"));
        try {
            mapper.insert(speech);
            return speech;
        } catch (Exception e) {
            log.error("SpeechServiceImpl insert speech: {}", speech);
            log.error("SpeechServiceImpl insertSpeech Exception", e);
            return null;
        }
    }

    public List<Speech> selectByIds(List<Long> ids){
        LambdaQueryWrapper<Speech> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(Speech::getId,ids);
        return baseMapper.selectList(wrapper);
    }

}
