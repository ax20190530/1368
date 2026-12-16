package com.hssystem.service.bgan.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hssystem.model.bgan.Sms;
import com.hssystem.mapper.bgan.SmsMapper;
import com.hssystem.model.bgan.Sms;
import com.hssystem.model.common.LonLat;
import com.hssystem.service.bgan.SmsService;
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
public class SmsServiceImpl extends ServiceImpl<SmsMapper, Sms> implements SmsService {

    @Resource
    SmsMapper mapper;

    @Resource
    GisService gisService;

    @Resource
    StrictControlService controlService;

    public Sms handleStrXml(String xmlString, Integer code) {
        JSONObject xmlJson = FastJsonUtil.xmlToFastJson(xmlString);
        if (StringUtils.isNull(xmlJson)) return null;
        JSONObject UserDataSet = xmlJson.getJSONObject("UserDataSet");
        if (StringUtils.isNull(UserDataSet)) return null;
        return insertSms(UserDataSet, code);
    }

    public Sms insertSms(JSONObject UserDataSet, Integer code) {

        Integer seriveCode = UserDataSet.getJSONObject("seriveCode").getInteger("#text");
        if (StringUtils.isNull(seriveCode) || !seriveCode.equals(code) || seriveCode != 7)return null;
        Sms sms = new Sms();
        sms.setFileNo(UserDataSet.getJSONObject("fileNo").getString("#text"));
        sms.setSystemType(UserDataSet.getJSONObject("systemType").getString("#text"));
        sms.setSatelliteId(UserDataSet.getJSONObject("satellitenNo").getInteger("#text"));
        sms.setModeNo(UserDataSet.getJSONObject("modemNo").getString("#text"));
        sms.setLDownFreq(UserDataSet.getJSONObject("LDownFrequenceNum").getString("#text"));
        sms.setLUpFreq(UserDataSet.getJSONObject("LUpFrequenceNum").getString("#text"));
        sms.setCDownFreq(UserDataSet.getJSONObject("CDownFrequenceNum").getInteger("#text"));
        sms.setCPolarity(UserDataSet.getJSONObject("CPolarity").getInteger("#text"));
        sms.setRegisterRef(UserDataSet.getJSONObject("regref").getString("#text"));
        sms.setSignalBcnid(UserDataSet.getJSONObject("sigBCnId").getString("#text"));
        sms.setSignalTbcnid(UserDataSet.getJSONObject("sigTBCnId").getString("#text"));
        sms.setUserBcnid(UserDataSet.getJSONObject("userBCnId").getString("#text"));
        sms.setUserTbcnid(UserDataSet.getJSONObject("userTBCnId").getString("#text"));
        sms.setSpotBeamId(UserDataSet.getJSONObject("spotBeamId").getInteger("#text"));
        sms.setServiceType(UserDataSet.getJSONObject("seriveType").getInteger("#text"));
        sms.setServiceCode(UserDataSet.getJSONObject("seriveCode").getInteger("#text"));
        sms.setCallDirection(UserDataSet.getJSONObject("callingDirection").getInteger("#text"));
        sms.setUeClassId(UserDataSet.getJSONObject("ueClass").getInteger("#text"));
        sms.setCipheringFlag(UserDataSet.getJSONObject("cipheringFlag").getInteger("#text"));
        sms.setImsi(UserDataSet.getJSONObject("imsi").getString("#text"));
        sms.setTmsi(UserDataSet.getJSONObject("tmsi").getString("#text"));
        sms.setImei(UserDataSet.getJSONObject("imei").getString("#text"));
        String imeisv = UserDataSet.getJSONObject(IMEISV).getString(TEXT);
        if (StringUtils.isNotNull(imeisv) && StringUtils.isNull(sms.getImsi()))sms.setImsi(imeisv.substring(0,imeisv.length() - 2));
        sms.setImeisv(imeisv);
        sms.setPtmsi(UserDataSet.getJSONObject("ptmsi").getString("#text"));
        sms.setCallerNumber(UserDataSet.getJSONObject("callingNumber").getString("#text"));
        sms.setCalledNumber(UserDataSet.getJSONObject("calledNumber").getString("#text"));
        sms.setPdpAddress(UserDataSet.getJSONObject("PDPAddress").getString("#text"));
        sms.setPdcpHeaderComp(UserDataSet.getJSONObject("PDCPHeaderComp").getInteger("#text"));
        Double longitude = UserDataSet.getJSONObject("longitude").getDouble("#text");
        Double latitude = UserDataSet.getJSONObject("latitude").getDouble("#text");

        if (Objects.isNull(longitude) || Objects.isNull(latitude)){
            LonLat lonLat = gisService.getLonLatBySpotBeamIdAndSatelliteId(sms.getSatelliteId(), sms.getSpotBeamId());
            if (Objects.nonNull(lonLat)){
                longitude = lonLat.getLongitude();
                latitude = lonLat.getLatitude();
            }
        }

        sms.setLongitude(longitude);
        sms.setLatitude(latitude);

        sms.setImportanceLevel(controlService.verifyControl(sms.getImsi(),sms.getImei(),sms.getCallerNumber(),sms.getCalledNumber()));

        sms.setStartTime(ConvertUtils.StringToLocalDateTime(UserDataSet.getJSONObject(START_TIME).getString(TEXT)));
        sms.setEndTime(ConvertUtils.StringToLocalDateTime(UserDataSet.getJSONObject(END_TIME).getString(TEXT)));
        sms.setFileType(UserDataSet.getJSONObject("fileType").getInteger("#text"));
        sms.setCallEndWay(UserDataSet.getJSONObject("callEndWay").getString("#text"));

        //短信内容
        sms.setProcessContent(UserDataSet.getJSONObject("smsData").getString("#text"));

        try {
            mapper.insert(sms);
            return sms;
        } catch (Exception e) {
            log.error("SmsServiceImpl insert sms: {}", sms);
            log.error("SmsServiceImpl insertSms Exception", e);
            return null;
        }
    }

    public List<Sms> selectByIds(List<Long> ids){
        LambdaQueryWrapper<Sms> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(Sms::getId,ids);
        return baseMapper.selectList(wrapper);
    }

}
