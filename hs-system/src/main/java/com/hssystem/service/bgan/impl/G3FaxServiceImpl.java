package com.hssystem.service.bgan.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hssystem.mapper.bgan.G3FaxMapper;
import com.hssystem.model.bgan.Audio;
import com.hssystem.model.bgan.G3Fax;
import com.hssystem.model.common.LonLat;
import com.hssystem.service.bgan.G3FaxService;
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
public class G3FaxServiceImpl extends ServiceImpl<G3FaxMapper, G3Fax> implements G3FaxService {

    @Resource
    G3FaxMapper mapper;

    @Resource
    GisService gisService;

    @Resource
    StrictControlService controlService;

    public G3Fax handleStrXml(String xmlString, Integer code) {
        JSONObject xmlJson = FastJsonUtil.xmlToFastJson(xmlString);
        if (StringUtils.isNull(xmlJson)) return null;
        JSONObject UserDataSet = xmlJson.getJSONObject("UserDataSet");
        if (StringUtils.isNull(UserDataSet)) return null;
        return handleG3Fax(UserDataSet, code);
    }

    public G3Fax handleG3Fax(JSONObject UserDataSet, Integer code) {
        Integer seriveCode = UserDataSet.getJSONObject("seriveCode").getInteger("#text");
        if (StringUtils.isNull(seriveCode) || !seriveCode.equals(code) || seriveCode != 8)return null;
        G3Fax g3Fax = new G3Fax();
        g3Fax.setFileNo(UserDataSet.getJSONObject("fileNo").getString("#text"));
        g3Fax.setSystemType(UserDataSet.getJSONObject("systemType").getString("#text"));
        g3Fax.setSatelliteId(UserDataSet.getJSONObject("satellitenNo").getInteger("#text"));
        g3Fax.setModeNo(UserDataSet.getJSONObject("modemNo").getString("#text"));
        g3Fax.setLDownFreq(UserDataSet.getJSONObject("LDownFrequenceNum").getString("#text"));
        g3Fax.setLUpFreq(UserDataSet.getJSONObject("LUpFrequenceNum").getString("#text"));
        g3Fax.setCDownFreq(UserDataSet.getJSONObject("CDownFrequenceNum").getInteger("#text"));
        g3Fax.setCPolarity(UserDataSet.getJSONObject("CPolarity").getInteger("#text"));
        g3Fax.setRegisterRef(UserDataSet.getJSONObject("regref").getString("#text"));
        g3Fax.setSignalBcnid(UserDataSet.getJSONObject("sigBCnId").getString("#text"));
        g3Fax.setSignalTbcnid(UserDataSet.getJSONObject("sigTBCnId").getString("#text"));
        g3Fax.setUserBcnid(UserDataSet.getJSONObject("userBCnId").getString("#text"));
        g3Fax.setUserTbcnid(UserDataSet.getJSONObject("userTBCnId").getString("#text"));
        g3Fax.setSpotBeamId(UserDataSet.getJSONObject("spotBeamId").getInteger("#text"));
        g3Fax.setServiceType(UserDataSet.getJSONObject("seriveType").getInteger("#text"));
        g3Fax.setServiceCode(UserDataSet.getJSONObject("seriveCode").getInteger("#text"));
        g3Fax.setCallDirection(UserDataSet.getJSONObject("callingDirection").getInteger("#text"));
        g3Fax.setUeClassId(UserDataSet.getJSONObject("ueClass").getInteger("#text"));
        g3Fax.setCipheringFlag(UserDataSet.getJSONObject("cipheringFlag").getInteger("#text"));
        g3Fax.setImsi(UserDataSet.getJSONObject("imsi").getString("#text"));
        g3Fax.setTmsi(UserDataSet.getJSONObject("tmsi").getString("#text"));
        g3Fax.setImei(UserDataSet.getJSONObject("imei").getString("#text"));
        String imeisv = UserDataSet.getJSONObject(IMEISV).getString(TEXT);
        if (StringUtils.isNotNull(imeisv) && StringUtils.isNull(g3Fax.getImsi()))g3Fax.setImsi(imeisv.substring(0,imeisv.length() - 2));
        g3Fax.setImeisv(imeisv);
        g3Fax.setPtmsi(UserDataSet.getJSONObject("ptmsi").getString("#text"));
        g3Fax.setCallerNumber(UserDataSet.getJSONObject("callingNumber").getString("#text"));
        g3Fax.setCalledNumber(UserDataSet.getJSONObject("calledNumber").getString("#text"));
        g3Fax.setPdpAddress(UserDataSet.getJSONObject("PDPAddress").getString("#text"));
        g3Fax.setPdcpHeaderComp(UserDataSet.getJSONObject("PDCPHeaderComp").getInteger("#text"));
        Double longitude = UserDataSet.getJSONObject("longitude").getDouble("#text");
        Double latitude = UserDataSet.getJSONObject("latitude").getDouble("#text");

        if (Objects.isNull(longitude) || Objects.isNull(latitude)){
            LonLat lonLat = gisService.getLonLatBySpotBeamIdAndSatelliteId(g3Fax.getSatelliteId(), g3Fax.getSpotBeamId());
            if (Objects.nonNull(lonLat)){
                longitude = lonLat.getLongitude();
                latitude = lonLat.getLatitude();
            }
        }

        g3Fax.setLongitude(longitude);
        g3Fax.setLatitude(latitude);

        g3Fax.setImportanceLevel(controlService.verifyControl(g3Fax.getImsi(),g3Fax.getImei(),g3Fax.getCallerNumber(),g3Fax.getCalledNumber()));

        g3Fax.setStartTime(ConvertUtils.StringToLocalDateTime(UserDataSet.getJSONObject(START_TIME).getString(TEXT)));
        g3Fax.setEndTime(ConvertUtils.StringToLocalDateTime(UserDataSet.getJSONObject(END_TIME).getString(TEXT)));
        g3Fax.setFileType(UserDataSet.getJSONObject("fileType").getInteger("#text"));
        g3Fax.setCallEndWay(UserDataSet.getJSONObject("callEndWay").getString("#text"));
        g3Fax.setFwdFilePath(UserDataSet.getJSONObject("fwdFilePath").getString("#text"));
        g3Fax.setRetFilePath(UserDataSet.getJSONObject("retFilePath").getString("#text"));
        return insert(g3Fax);
    }

    public G3Fax insert(G3Fax g3Fax){
        try {
            mapper.insert(g3Fax);
            return g3Fax;
        }catch (Exception e){
            log.error("G3FaxServiceImpl insert G3Fax: {} || G3FaxServiceImpl insert G3Fax Exception :{}",g3Fax, e);
            return null;
        }
    }

}
