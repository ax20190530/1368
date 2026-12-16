package com.hssystem.service.bgan.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hssystem.model.bgan.Ip;
import com.hssystem.mapper.bgan.IpMapper;
import com.hssystem.model.common.LonLat;
import com.hssystem.service.bgan.IpService;
import com.hssystem.service.bgan.StrictControlService;
import com.hssystem.service.common.GisService;
import com.hssystem.utils.ConvertUtils;
import com.hssystem.utils.FastJsonUtil;
import com.hssystem.utils.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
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
public class IpServiceImpl extends ServiceImpl<IpMapper, Ip> implements IpService {

    @Resource
    IpMapper mapper;

    @Resource
    GisService gisService;

    @Resource
    StrictControlService controlService;

    public Ip handleStrXml(String xmlString, Integer code) {
        JSONObject xmlJson = FastJsonUtil.xmlToFastJson(xmlString);
        if (StringUtils.isNull(xmlJson)) return null;
        JSONObject UserDataSet = xmlJson.getJSONObject("UserDataSet");
        if (StringUtils.isNull(UserDataSet)) return null;
        return handleIp(UserDataSet, code);
    }

    public Ip handleIp(JSONObject UserDataSet, Integer code) {
        Integer seriveCode = UserDataSet.getJSONObject("seriveCode").getInteger("#text");
        if (StringUtils.isNull(seriveCode) || !seriveCode.equals(code) || seriveCode != 5)return null;
        Ip ip = new Ip();
        ip.setFileNo(UserDataSet.getJSONObject("fileNo").getString("#text"));
        ip.setSystemType(UserDataSet.getJSONObject("systemType").getString("#text"));
        ip.setSatelliteId(UserDataSet.getJSONObject("satellitenNo").getInteger("#text"));
        ip.setModeNo(UserDataSet.getJSONObject("modemNo").getString("#text"));
        ip.setLDownFreq(UserDataSet.getJSONObject("LDownFrequenceNum").getString("#text"));
        ip.setLUpFreq(UserDataSet.getJSONObject("LUpFrequenceNum").getString("#text"));
        ip.setCDownFreq(UserDataSet.getJSONObject("CDownFrequenceNum").getInteger("#text"));
        ip.setCPolarity(UserDataSet.getJSONObject("CPolarity").getInteger("#text"));
        ip.setRegisterRef(UserDataSet.getJSONObject("regref").getString("#text"));
        ip.setSignalBcnid(UserDataSet.getJSONObject("sigBCnId").getString("#text"));
        ip.setSignalTbcnid(UserDataSet.getJSONObject("sigTBCnId").getString("#text"));
        ip.setUserBcnid(UserDataSet.getJSONObject("userBCnId").getString("#text"));
        ip.setUserTbcnid(UserDataSet.getJSONObject("userTBCnId").getString("#text"));
        ip.setSpotBeamId(UserDataSet.getJSONObject("spotBeamId").getInteger("#text"));
        ip.setServiceType(UserDataSet.getJSONObject("seriveType").getInteger("#text"));
        ip.setServiceCode(UserDataSet.getJSONObject("seriveCode").getInteger("#text"));
        ip.setCallDirection(UserDataSet.getJSONObject("callingDirection").getInteger("#text"));
        ip.setUeClassId(UserDataSet.getJSONObject("ueClass").getInteger("#text"));
        ip.setCipheringFlag(UserDataSet.getJSONObject("cipheringFlag").getInteger("#text"));
        ip.setImsi(UserDataSet.getJSONObject("imsi").getString("#text"));
        ip.setTmsi(UserDataSet.getJSONObject("tmsi").getString("#text"));
        ip.setImei(UserDataSet.getJSONObject("imei").getString("#text"));
        String imeisv = UserDataSet.getJSONObject(IMEISV).getString(TEXT);
        if (StringUtils.isNotNull(imeisv) && StringUtils.isNull(ip.getImsi()))ip.setImsi(imeisv.substring(0,imeisv.length() - 2));
        ip.setImeisv(imeisv);
        ip.setPtmsi(UserDataSet.getJSONObject("ptmsi").getString("#text"));
        ip.setCallerNumber(UserDataSet.getJSONObject("callingNumber").getString("#text"));
        ip.setCalledNumber(UserDataSet.getJSONObject("calledNumber").getString("#text"));
        ip.setPdpAddress(UserDataSet.getJSONObject("PDPAddress").getString("#text"));
        ip.setPdcpHeaderComp(UserDataSet.getJSONObject("PDCPHeaderComp").getInteger("#text"));
        Double longitude = UserDataSet.getJSONObject("longitude").getDouble("#text");
        Double latitude = UserDataSet.getJSONObject("latitude").getDouble("#text");

        if (Objects.isNull(longitude) || Objects.isNull(latitude)){
            LonLat lonLat = gisService.getLonLatBySpotBeamIdAndSatelliteId(ip.getSatelliteId(), ip.getSpotBeamId());
            if (Objects.nonNull(lonLat)){
                longitude = lonLat.getLongitude();
                latitude = lonLat.getLatitude();
            }
        }

        ip.setLongitude(longitude);
        ip.setLatitude(latitude);

        ip.setImportanceLevel(controlService.verifyControl(ip.getImsi(),ip.getImei(),ip.getCallerNumber(),ip.getCalledNumber()));

        ip.setStartTime(ConvertUtils.StringToLocalDateTime(UserDataSet.getJSONObject(START_TIME).getString(TEXT)));
        ip.setEndTime(ConvertUtils.StringToLocalDateTime(UserDataSet.getJSONObject(END_TIME).getString(TEXT)));
        ip.setFileType(UserDataSet.getJSONObject("fileType").getInteger("#text"));
        ip.setCallEndWay(UserDataSet.getJSONObject("callEndWay").getString("#text"));
        ip.setFwdFilePath(UserDataSet.getJSONObject("fwdFilePath").getString("#text"));
        ip.setRetFilePath(UserDataSet.getJSONObject("retFilePath").getString("#text"));
        return insert(ip);
    }

    public Ip insert(Ip ip){
        try {
            mapper.insert(ip);
            return ip;
        }catch (Exception e){
            log.error("IpServiceImpl insert Ip: {} || IpServiceImpl insert Ip Exception :{}",ip, e);
            return null;
        }
    }


    public List<Ip> selectByIds(List<Long> ids){
        LambdaQueryWrapper<Ip> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(Ip::getId,ids);
        return mapper.selectList(wrapper);
    }


}
