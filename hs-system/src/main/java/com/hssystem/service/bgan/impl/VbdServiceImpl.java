package com.hssystem.service.bgan.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hssystem.mapper.bgan.VbdMapper;
import com.hssystem.model.bgan.Vbd;
import com.hssystem.model.common.LonLat;
import com.hssystem.service.bgan.StrictControlService;
import com.hssystem.service.bgan.VbdService;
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
public class VbdServiceImpl extends ServiceImpl<VbdMapper, Vbd> implements VbdService {

    @Resource
    VbdMapper mapper;

    @Resource
    GisService gisService;

    @Resource
    StrictControlService controlService;

    public Vbd handleStrXml(String xmlString, Integer code) {
        JSONObject xmlJson = FastJsonUtil.xmlToFastJson(xmlString);
        if (StringUtils.isNull(xmlJson)) return null;
        JSONObject UserDataSet = xmlJson.getJSONObject("UserDataSet");
        if (StringUtils.isNull(UserDataSet)) return null;
        return insertVbd(UserDataSet, code);
    }

    public Vbd insertVbd(JSONObject UserDataSet, Integer code) {

        Integer seriveCode = UserDataSet.getJSONObject("seriveCode").getInteger("#text");
        if (StringUtils.isNull(seriveCode) || !seriveCode.equals(code) || seriveCode != 6)return null;
        Vbd vbd = new Vbd();
        vbd.setFileNo(UserDataSet.getJSONObject("fileNo").getString("#text"));
        vbd.setSystemType(UserDataSet.getJSONObject("systemType").getString("#text"));
        vbd.setSatelliteId(UserDataSet.getJSONObject("satellitenNo").getInteger("#text"));
        vbd.setModeNo(UserDataSet.getJSONObject("modemNo").getString("#text"));
        vbd.setLDownFreq(UserDataSet.getJSONObject("LDownFrequenceNum").getString("#text"));
        vbd.setLUpFreq(UserDataSet.getJSONObject("LUpFrequenceNum").getString("#text"));
        vbd.setCDownFreq(UserDataSet.getJSONObject("CDownFrequenceNum").getInteger("#text"));
        vbd.setCPolarity(UserDataSet.getJSONObject("CPolarity").getInteger("#text"));
        vbd.setRegisterRef(UserDataSet.getJSONObject("regref").getString("#text"));
        vbd.setSignalBcnid(UserDataSet.getJSONObject("sigBCnId").getString("#text"));
        vbd.setSignalTbcnid(UserDataSet.getJSONObject("sigTBCnId").getString("#text"));
        vbd.setUserBcnid(UserDataSet.getJSONObject("userBCnId").getString("#text"));
        vbd.setUserTbcnid(UserDataSet.getJSONObject("userTBCnId").getString("#text"));
        vbd.setSpotBeamId(UserDataSet.getJSONObject("spotBeamId").getInteger("#text"));
        vbd.setServiceType(UserDataSet.getJSONObject("seriveType").getInteger("#text"));
        vbd.setServiceCode(UserDataSet.getJSONObject("seriveCode").getInteger("#text"));
        vbd.setCallDirection(UserDataSet.getJSONObject("callingDirection").getInteger("#text"));
        vbd.setUeClassId(UserDataSet.getJSONObject("ueClass").getInteger("#text"));
        vbd.setCipheringFlag(UserDataSet.getJSONObject("cipheringFlag").getInteger("#text"));
        vbd.setImsi(UserDataSet.getJSONObject("imsi").getString("#text"));
        vbd.setTmsi(UserDataSet.getJSONObject("tmsi").getString("#text"));
        vbd.setImei(UserDataSet.getJSONObject("imei").getString("#text"));
        String imeisv = UserDataSet.getJSONObject(IMEISV).getString(TEXT);
        if (StringUtils.isNotNull(imeisv) && StringUtils.isNull(vbd.getImsi()))vbd.setImsi(imeisv.substring(0,imeisv.length() - 2));
        vbd.setImeisv(imeisv);
        vbd.setPtmsi(UserDataSet.getJSONObject("ptmsi").getString("#text"));
        vbd.setCallerNumber(UserDataSet.getJSONObject("callingNumber").getString("#text"));
        vbd.setCalledNumber(UserDataSet.getJSONObject("calledNumber").getString("#text"));
        vbd.setPdpAddress(UserDataSet.getJSONObject("PDPAddress").getString("#text"));
        vbd.setPdcpHeaderComp(UserDataSet.getJSONObject("PDCPHeaderComp").getInteger("#text"));
        Double longitude = UserDataSet.getJSONObject("longitude").getDouble("#text");
        Double latitude = UserDataSet.getJSONObject("latitude").getDouble("#text");

        if (Objects.isNull(longitude) || Objects.isNull(latitude)){
            LonLat lonLat = gisService.getLonLatBySpotBeamIdAndSatelliteId(vbd.getSatelliteId(), vbd.getSpotBeamId());
            if (Objects.nonNull(lonLat)){
                longitude = lonLat.getLongitude();
                latitude = lonLat.getLatitude();
            }
        }

        vbd.setLongitude(longitude);
        vbd.setLatitude(latitude);

        vbd.setImportanceLevel(controlService.verifyControl(vbd.getImsi(),vbd.getImei(),vbd.getCallerNumber(),vbd.getCalledNumber()));

        vbd.setStartTime(ConvertUtils.StringToLocalDateTime(UserDataSet.getJSONObject(START_TIME).getString(TEXT)));
        vbd.setEndTime(ConvertUtils.StringToLocalDateTime(UserDataSet.getJSONObject(END_TIME).getString(TEXT)));
        vbd.setFileType(UserDataSet.getJSONObject("fileType").getInteger("#text"));
        vbd.setCallEndWay(UserDataSet.getJSONObject("callEndWay").getString("#text"));
        try {
            mapper.insert(vbd);
            return vbd;
        } catch (Exception e) {
            log.error("VbdServiceImpl insert vbd: {}", vbd);
            log.error("VbdServiceImpl insertVbd Exception", e);
            return null;
        }
    }

}
