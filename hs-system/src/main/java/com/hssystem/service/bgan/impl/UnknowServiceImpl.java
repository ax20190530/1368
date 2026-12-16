package com.hssystem.service.bgan.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hssystem.mapper.bgan.UnknowMapper;
import com.hssystem.model.bgan.Unknow;
import com.hssystem.model.common.LonLat;
import com.hssystem.service.bgan.StrictControlService;
import com.hssystem.service.bgan.UnknowService;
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
public class UnknowServiceImpl extends ServiceImpl<UnknowMapper, Unknow> implements UnknowService {

    @Resource
    UnknowMapper mapper;

    @Resource
    GisService gisService;

    @Resource
    StrictControlService controlService;

    public Unknow handleStrXml(String xmlString, Integer code) {
        JSONObject xmlJson = FastJsonUtil.xmlToFastJson(xmlString);
        if (StringUtils.isNull(xmlJson)) return null;
        JSONObject UserDataSet = xmlJson.getJSONObject("UserDataSet");
        if (StringUtils.isNull(UserDataSet)) return null;
        return insertUnknow(UserDataSet, code);
    }

    public Unknow insertUnknow(JSONObject UserDataSet, Integer code) {

        Integer seriveCode = UserDataSet.getJSONObject("seriveCode").getInteger("#text");
        if (StringUtils.isNull(seriveCode) || !seriveCode.equals(code) || seriveCode != 0)return null;
        Unknow unknow = new Unknow();
        unknow.setFileNo(UserDataSet.getJSONObject("fileNo").getString("#text"));
        unknow.setSystemType(UserDataSet.getJSONObject("systemType").getString("#text"));
        unknow.setSatelliteId(UserDataSet.getJSONObject("satellitenNo").getInteger("#text"));
        unknow.setModeNo(UserDataSet.getJSONObject("modemNo").getString("#text"));
        unknow.setLDownFreq(UserDataSet.getJSONObject("LDownFrequenceNum").getString("#text"));
        unknow.setLUpFreq(UserDataSet.getJSONObject("LUpFrequenceNum").getString("#text"));
        unknow.setCDownFreq(UserDataSet.getJSONObject("CDownFrequenceNum").getInteger("#text"));
        unknow.setCPolarity(UserDataSet.getJSONObject("CPolarity").getInteger("#text"));
        unknow.setRegisterRef(UserDataSet.getJSONObject("regref").getString("#text"));
        unknow.setSignalBcnid(UserDataSet.getJSONObject("sigBCnId").getString("#text"));
        unknow.setSignalTbcnid(UserDataSet.getJSONObject("sigTBCnId").getString("#text"));
        unknow.setUserBcnid(UserDataSet.getJSONObject("userBCnId").getString("#text"));
        unknow.setUserTbcnid(UserDataSet.getJSONObject("userTBCnId").getString("#text"));
        unknow.setSpotBeamId(UserDataSet.getJSONObject("spotBeamId").getInteger("#text"));
        unknow.setServiceType(UserDataSet.getJSONObject("seriveType").getInteger("#text"));
        unknow.setServiceCode(UserDataSet.getJSONObject("seriveCode").getInteger("#text"));
        unknow.setCallDirection(UserDataSet.getJSONObject("callingDirection").getInteger("#text"));
        unknow.setUeClassId(UserDataSet.getJSONObject("ueClass").getInteger("#text"));
        unknow.setCipheringFlag(UserDataSet.getJSONObject("cipheringFlag").getInteger("#text"));
        unknow.setImsi(UserDataSet.getJSONObject("imsi").getString("#text"));
        unknow.setTmsi(UserDataSet.getJSONObject("tmsi").getString("#text"));
        unknow.setImei(UserDataSet.getJSONObject("imei").getString("#text"));
        String imeisv = UserDataSet.getJSONObject(IMEISV).getString(TEXT);
        if (StringUtils.isNotNull(imeisv) && StringUtils.isNull(unknow.getImsi()))unknow.setImsi(imeisv.substring(0,imeisv.length() - 2));
        unknow.setImeisv(imeisv);
        unknow.setPtmsi(UserDataSet.getJSONObject("ptmsi").getString("#text"));
        unknow.setCallerNumber(UserDataSet.getJSONObject("callingNumber").getString("#text"));
        unknow.setCalledNumber(UserDataSet.getJSONObject("calledNumber").getString("#text"));
        unknow.setPdpAddress(UserDataSet.getJSONObject("PDPAddress").getString("#text"));
        unknow.setPdcpHeaderComp(UserDataSet.getJSONObject("PDCPHeaderComp").getInteger("#text"));
        Double longitude = UserDataSet.getJSONObject("longitude").getDouble("#text");
        Double latitude = UserDataSet.getJSONObject("latitude").getDouble("#text");

        if (Objects.isNull(longitude) || Objects.isNull(latitude)){
            LonLat lonLat = gisService.getLonLatBySpotBeamIdAndSatelliteId(unknow.getSatelliteId(), unknow.getSpotBeamId());
            if (Objects.nonNull(lonLat)){
                longitude = lonLat.getLongitude();
                latitude = lonLat.getLatitude();
            }
        }

        unknow.setLongitude(longitude);
        unknow.setLatitude(latitude);

        unknow.setImportanceLevel(controlService.verifyControl(unknow.getImsi(),unknow.getImei(),unknow.getCallerNumber(),unknow.getCalledNumber()));

        unknow.setStartTime(ConvertUtils.StringToLocalDateTime(UserDataSet.getJSONObject(START_TIME).getString(TEXT)));
        unknow.setEndTime(ConvertUtils.StringToLocalDateTime(UserDataSet.getJSONObject(END_TIME).getString(TEXT)));
        unknow.setFileType(UserDataSet.getJSONObject("fileType").getInteger("#text"));
        unknow.setCallEndWay(UserDataSet.getJSONObject("callEndWay").getString("#text"));
        mapper.insert(unknow);
        try {
            log.error("G3FaxServiceImpl insert unknow: {}", unknow);
            return unknow;
        } catch (Exception e) {
            log.error("G3FaxServiceImpl insertUnknow Exception", e);
            return null;
        }
    }

}
