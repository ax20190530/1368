package com.hssystem.service.bgan.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hssystem.mapper.bgan.UdiIsdnMapper;
import com.hssystem.model.bgan.UdiIsdn;
import com.hssystem.model.common.LonLat;
import com.hssystem.service.bgan.StrictControlService;
import com.hssystem.service.bgan.UdiIsdnService;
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
public class UdiIsdnServiceImpl extends ServiceImpl<UdiIsdnMapper, UdiIsdn> implements UdiIsdnService {

    @Resource
    UdiIsdnMapper mapper;

    @Resource
    GisService gisService;

    @Resource
    StrictControlService controlService;

    public UdiIsdn handleStrXml(String xmlString, Integer code) {
        JSONObject xmlJson = FastJsonUtil.xmlToFastJson(xmlString);
        if (StringUtils.isNull(xmlJson)) return null;
        JSONObject UserDataSet = xmlJson.getJSONObject("UserDataSet");
        if (StringUtils.isNull(UserDataSet)) return null;
        return insertUdiIsdn(UserDataSet, code);
    }

    public UdiIsdn insertUdiIsdn(JSONObject UserDataSet, Integer code) {

        Integer seriveCode = UserDataSet.getJSONObject("seriveCode").getInteger("#text");
        if (StringUtils.isNull(seriveCode) || !seriveCode.equals(code) || seriveCode != 3)return null;
        UdiIsdn udiIsdn = new UdiIsdn();
        udiIsdn.setFileNo(UserDataSet.getJSONObject("fileNo").getString("#text"));
        udiIsdn.setSystemType(UserDataSet.getJSONObject("systemType").getString("#text"));
        udiIsdn.setSatelliteId(UserDataSet.getJSONObject("satellitenNo").getInteger("#text"));
        udiIsdn.setModeNo(UserDataSet.getJSONObject("modemNo").getString("#text"));
        udiIsdn.setLDownFreq(UserDataSet.getJSONObject("LDownFrequenceNum").getString("#text"));
        udiIsdn.setLUpFreq(UserDataSet.getJSONObject("LUpFrequenceNum").getString("#text"));
        udiIsdn.setCDownFreq(UserDataSet.getJSONObject("CDownFrequenceNum").getInteger("#text"));
        udiIsdn.setCPolarity(UserDataSet.getJSONObject("CPolarity").getInteger("#text"));
        udiIsdn.setRegisterRef(UserDataSet.getJSONObject("regref").getString("#text"));
        udiIsdn.setSignalBcnid(UserDataSet.getJSONObject("sigBCnId").getString("#text"));
        udiIsdn.setSignalTbcnid(UserDataSet.getJSONObject("sigTBCnId").getString("#text"));
        udiIsdn.setUserBcnid(UserDataSet.getJSONObject("userBCnId").getString("#text"));
        udiIsdn.setUserTbcnid(UserDataSet.getJSONObject("userTBCnId").getString("#text"));
        udiIsdn.setSpotBeamId(UserDataSet.getJSONObject("spotBeamId").getInteger("#text"));
        udiIsdn.setServiceType(UserDataSet.getJSONObject("seriveType").getInteger("#text"));
        udiIsdn.setServiceCode(UserDataSet.getJSONObject("seriveCode").getInteger("#text"));
        udiIsdn.setCallDirection(UserDataSet.getJSONObject("callingDirection").getInteger("#text"));
        udiIsdn.setUeClassId(UserDataSet.getJSONObject("ueClass").getInteger("#text"));
        udiIsdn.setCipheringFlag(UserDataSet.getJSONObject("cipheringFlag").getInteger("#text"));
        udiIsdn.setImsi(UserDataSet.getJSONObject("imsi").getString("#text"));
        udiIsdn.setTmsi(UserDataSet.getJSONObject("tmsi").getString("#text"));
        udiIsdn.setImei(UserDataSet.getJSONObject("imei").getString("#text"));
        String imeisv = UserDataSet.getJSONObject(IMEISV).getString(TEXT);
        if (StringUtils.isNotNull(imeisv) && StringUtils.isNull(udiIsdn.getImsi()))udiIsdn.setImsi(imeisv.substring(0,imeisv.length() - 2));
        udiIsdn.setImeisv(imeisv);
        udiIsdn.setPtmsi(UserDataSet.getJSONObject("ptmsi").getString("#text"));
        udiIsdn.setCallerNumber(UserDataSet.getJSONObject("callingNumber").getString("#text"));
        udiIsdn.setCalledNumber(UserDataSet.getJSONObject("calledNumber").getString("#text"));
        udiIsdn.setPdpAddress(UserDataSet.getJSONObject("PDPAddress").getString("#text"));
        udiIsdn.setPdcpHeaderComp(UserDataSet.getJSONObject("PDCPHeaderComp").getInteger("#text"));
        Double longitude = UserDataSet.getJSONObject("longitude").getDouble("#text");
        Double latitude = UserDataSet.getJSONObject("latitude").getDouble("#text");

        if (Objects.isNull(longitude) || Objects.isNull(latitude)){
            LonLat lonLat = gisService.getLonLatBySpotBeamIdAndSatelliteId(udiIsdn.getSatelliteId(), udiIsdn.getSpotBeamId());
            if (Objects.nonNull(lonLat)){
                longitude = lonLat.getLongitude();
                latitude = lonLat.getLatitude();
            }
        }

        udiIsdn.setLongitude(longitude);
        udiIsdn.setLatitude(latitude);

        udiIsdn.setImportanceLevel(controlService.verifyControl(udiIsdn.getImsi(),udiIsdn.getImei(),udiIsdn.getCallerNumber(),udiIsdn.getCalledNumber()));

        udiIsdn.setStartTime(ConvertUtils.StringToLocalDateTime(UserDataSet.getJSONObject(START_TIME).getString(TEXT)));
        udiIsdn.setEndTime(ConvertUtils.StringToLocalDateTime(UserDataSet.getJSONObject(END_TIME).getString(TEXT)));
        udiIsdn.setFileType(UserDataSet.getJSONObject("fileType").getInteger("#text"));
        udiIsdn.setCallEndWay(UserDataSet.getJSONObject("callEndWay").getString("#text"));
        udiIsdn.setFwdFilePath(UserDataSet.getJSONObject("fwdFilePath").getString("#text"));
        udiIsdn.setRetFilePath(UserDataSet.getJSONObject("retFilePath").getString("#text"));
        try {
            mapper.insert(udiIsdn);
            return udiIsdn;
        } catch (Exception e) {
            log.error("UdiIsdnServiceImpl insert udiIsdn: {}", udiIsdn);
            log.error("UdiIsdnServiceImpl insertUdiIsdn Exception", e);
            return null;
        }
    }

}
