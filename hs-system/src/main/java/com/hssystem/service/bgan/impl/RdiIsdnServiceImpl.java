package com.hssystem.service.bgan.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hssystem.mapper.bgan.RdiIsdnMapper;
import com.hssystem.model.bgan.Ip;
import com.hssystem.model.bgan.RdiIsdn;
import com.hssystem.model.common.LonLat;
import com.hssystem.service.bgan.RdiIsdnService;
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
public class RdiIsdnServiceImpl extends ServiceImpl<RdiIsdnMapper, RdiIsdn> implements RdiIsdnService {

    @Resource
    RdiIsdnMapper mapper;

    @Resource
    GisService gisService;

    @Resource
    StrictControlService controlService;

    public RdiIsdn handleStrXml(String xmlString, Integer code) {
        JSONObject xmlJson = FastJsonUtil.xmlToFastJson(xmlString);
        if (StringUtils.isNull(xmlJson)) return null;
        JSONObject UserDataSet = xmlJson.getJSONObject("UserDataSet");
        if (StringUtils.isNull(UserDataSet)) return null;
        return handleRdiIsdn(UserDataSet, code);
    }

    public RdiIsdn handleRdiIsdn(JSONObject UserDataSet, Integer code) {

        Integer seriveCode = UserDataSet.getJSONObject("seriveCode").getInteger("#text");
        if (StringUtils.isNull(seriveCode) || !seriveCode.equals(code) || seriveCode != 4)return null;
        RdiIsdn rdiIsdn = new RdiIsdn();
        rdiIsdn.setFileNo(UserDataSet.getJSONObject("fileNo").getString("#text"));
        rdiIsdn.setSystemType(UserDataSet.getJSONObject("systemType").getString("#text"));
        rdiIsdn.setSatelliteId(UserDataSet.getJSONObject("satellitenNo").getInteger("#text"));
        rdiIsdn.setModeNo(UserDataSet.getJSONObject("modemNo").getString("#text"));
        rdiIsdn.setLDownFreq(UserDataSet.getJSONObject("LDownFrequenceNum").getString("#text"));
        rdiIsdn.setLUpFreq(UserDataSet.getJSONObject("LUpFrequenceNum").getString("#text"));
        rdiIsdn.setCDownFreq(UserDataSet.getJSONObject("CDownFrequenceNum").getInteger("#text"));
        rdiIsdn.setCPolarity(UserDataSet.getJSONObject("CPolarity").getInteger("#text"));
        rdiIsdn.setRegisterRef(UserDataSet.getJSONObject("regref").getString("#text"));
        rdiIsdn.setSignalBcnid(UserDataSet.getJSONObject("sigBCnId").getString("#text"));
        rdiIsdn.setSignalTbcnid(UserDataSet.getJSONObject("sigTBCnId").getString("#text"));
        rdiIsdn.setUserBcnid(UserDataSet.getJSONObject("userBCnId").getString("#text"));
        rdiIsdn.setUserTbcnid(UserDataSet.getJSONObject("userTBCnId").getString("#text"));
        rdiIsdn.setSpotBeamId(UserDataSet.getJSONObject("spotBeamId").getInteger("#text"));
        rdiIsdn.setServiceType(UserDataSet.getJSONObject("seriveType").getInteger("#text"));
        rdiIsdn.setServiceCode(UserDataSet.getJSONObject("seriveCode").getInteger("#text"));
        rdiIsdn.setCallDirection(UserDataSet.getJSONObject("callingDirection").getInteger("#text"));
        rdiIsdn.setUeClassId(UserDataSet.getJSONObject("ueClass").getInteger("#text"));
        rdiIsdn.setCipheringFlag(UserDataSet.getJSONObject("cipheringFlag").getInteger("#text"));
        rdiIsdn.setImsi(UserDataSet.getJSONObject("imsi").getString("#text"));
        rdiIsdn.setTmsi(UserDataSet.getJSONObject("tmsi").getString("#text"));
        rdiIsdn.setImei(UserDataSet.getJSONObject("imei").getString("#text"));
        String imeisv = UserDataSet.getJSONObject(IMEISV).getString(TEXT);
        if (StringUtils.isNotNull(imeisv) && StringUtils.isNull(rdiIsdn.getImsi()))rdiIsdn.setImsi(imeisv.substring(0,imeisv.length() - 2));
        rdiIsdn.setImeisv(imeisv);
        rdiIsdn.setPtmsi(UserDataSet.getJSONObject("ptmsi").getString("#text"));
        rdiIsdn.setCallerNumber(UserDataSet.getJSONObject("callingNumber").getString("#text"));
        rdiIsdn.setCalledNumber(UserDataSet.getJSONObject("calledNumber").getString("#text"));
        rdiIsdn.setPdpAddress(UserDataSet.getJSONObject("PDPAddress").getString("#text"));
        rdiIsdn.setPdcpHeaderComp(UserDataSet.getJSONObject("PDCPHeaderComp").getInteger("#text"));
        Double longitude = UserDataSet.getJSONObject("longitude").getDouble("#text");
        Double latitude = UserDataSet.getJSONObject("latitude").getDouble("#text");

        if (Objects.isNull(longitude) || Objects.isNull(latitude)){
            LonLat lonLat = gisService.getLonLatBySpotBeamIdAndSatelliteId(rdiIsdn.getSatelliteId(), rdiIsdn.getSpotBeamId());
            if (Objects.nonNull(lonLat)){
                longitude = lonLat.getLongitude();
                latitude = lonLat.getLatitude();
            }
        }

        rdiIsdn.setLongitude(longitude);
        rdiIsdn.setLatitude(latitude);

        rdiIsdn.setImportanceLevel(controlService.verifyControl(rdiIsdn.getImsi(),rdiIsdn.getImei(),rdiIsdn.getCallerNumber(),rdiIsdn.getCalledNumber()));

        rdiIsdn.setStartTime(ConvertUtils.StringToLocalDateTime(UserDataSet.getJSONObject(START_TIME).getString(TEXT)));
        rdiIsdn.setEndTime(ConvertUtils.StringToLocalDateTime(UserDataSet.getJSONObject(END_TIME).getString(TEXT)));
        rdiIsdn.setFileType(UserDataSet.getJSONObject("fileType").getInteger("#text"));
        rdiIsdn.setCallEndWay(UserDataSet.getJSONObject("callEndWay").getString("#text"));
        rdiIsdn.setFwdFilePath(UserDataSet.getJSONObject("fwdFilePath").getString("#text"));
        rdiIsdn.setRetFilePath(UserDataSet.getJSONObject("retFilePath").getString("#text"));
        return insert(rdiIsdn);
    }

    public RdiIsdn insert(RdiIsdn rdiIsdn){
        try {
            mapper.insert(rdiIsdn);
            return rdiIsdn;
        }catch (Exception e){
            log.error("RdiIsdnServiceImpl insert RdiIsdn: {} || RdiIsdnServiceImpl insert RdiIsdn Exception :{}",rdiIsdn, e);
            return null;
        }
    }

}
