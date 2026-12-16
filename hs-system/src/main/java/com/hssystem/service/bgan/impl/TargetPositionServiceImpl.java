package com.hssystem.service.bgan.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hssystem.dto.bgan.TargetPositionDTO;
import com.hssystem.dto.bgan.TargetPositionQueryDTO;
import com.hssystem.mapper.bgan.TargetPositionMapper;
import com.hssystem.model.bgan.TargetPosition;
import com.hssystem.service.bgan.StrictControlService;
import com.hssystem.service.bgan.TargetPositionService;
import com.hssystem.utils.BeanUtils;
import com.hssystem.utils.FastJsonUtil;
import com.hssystem.utils.StringUtils;
import com.hssystem.vo.bgan.PositionVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Objects;

import static com.hssystem.common.constant.SignalDataConstants.UE_POSITION_RESPONSE_SPOT_BEAM_ID;
import static com.hssystem.common.constant.SignalDataConstants.UE_POSITION_RESPONSE_TYPE;
import static com.hssystem.common.constant.XmlConstants.TEXT;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author xxxx
 * @since 2024-01-29
 */
@Service
@Slf4j
public class TargetPositionServiceImpl extends ServiceImpl<TargetPositionMapper, TargetPosition> implements TargetPositionService {

    @Resource
    TargetPositionMapper mapper;

    @Resource
    StrictControlService controlService;

    public TargetPosition handleStrXml(String xmlString) {
        try {
            JSONObject xmlJson = FastJsonUtil.xmlToFastJson(xmlString);
            if (xmlJson == null) return null;
            JSONObject LocationDataSet = xmlJson.getJSONObject("LocationDataSet");
            if (LocationDataSet == null)return null;
            TargetPosition targetPosition = new TargetPosition();
            targetPosition.setUserId(LocationDataSet.getJSONObject("userId").getString("#text"));
            targetPosition.setFileNo(LocationDataSet.getJSONObject("fileNo").getString("#text"));
            targetPosition.setSatelliteId(LocationDataSet.getJSONObject("satellitenNo").getInteger("#text"));
            targetPosition.setSystemType(LocationDataSet.getJSONObject("systemType").getString("#text"));
            targetPosition.setModeNo(LocationDataSet.getJSONObject("modemNo").getString("#text"));
            targetPosition.setLUpFreq(LocationDataSet.getJSONObject("LUpFreqNum").getInteger("#text"));
            targetPosition.setCDownFreq(LocationDataSet.getJSONObject("CDownFreqNum").getInteger("#text"));
            targetPosition.setCPolarity(LocationDataSet.getJSONObject("CPolarity").getInteger("#text"));
            targetPosition.setRegisterRef(LocationDataSet.getJSONObject("regref").getString("#text"));
            targetPosition.setSignalBcnid(LocationDataSet.getJSONObject("sigBCnId").getString("#text"));
            targetPosition.setSignalTempBcnid(LocationDataSet.getJSONObject("sigTBCnId").getString("#text"));
            targetPosition.setSpotBeamId(LocationDataSet.getJSONObject("spotBeamId").getInteger("#text"));
            targetPosition.setUeClassId(LocationDataSet.getJSONObject("ueClass").getInteger("#text"));
            targetPosition.setCipheringFlag(LocationDataSet.getJSONObject("cipheringFlag").getInteger("#text"));
            targetPosition.setImsi(LocationDataSet.getJSONObject("imsi").getString("#text"));
            targetPosition.setPtmsi(LocationDataSet.getJSONObject("ptmsi").getString("#text"));
            targetPosition.setTmsi(LocationDataSet.getJSONObject("tmsi").getString("#text"));
            targetPosition.setImei(LocationDataSet.getJSONObject("imei").getString("#text"));
            targetPosition.setImeisv(LocationDataSet.getJSONObject("imeisv").getString("#text"));

            targetPosition.setImportanceLevel(controlService.verifyControl(targetPosition.getImsi(),targetPosition.getImei(),null,null));

            targetPosition.setPublichKeyIndex(LocationDataSet.getJSONObject("publicKeyIndex").getString("#text"));
            targetPosition.setGpsDataLen(LocationDataSet.getJSONObject("GPSDataLen").getInteger("#text"));
            targetPosition.setGpsData(LocationDataSet.getJSONObject("GPSData").getString("#text"));
            targetPosition.setGpsTime(LocationDataSet.getJSONObject("GPSTime").getDate("#text"));
            targetPosition.setStartTime(LocationDataSet.getJSONObject("startTime").getDate("#text"));
            targetPosition.setLongitude(LocationDataSet.getJSONObject("longitude").getDouble("#text"));
            targetPosition.setLatitude(LocationDataSet.getJSONObject("latitude").getDouble("#text"));
            targetPosition.setUePositionResponseType(LocationDataSet.getJSONObject(UE_POSITION_RESPONSE_TYPE).getInteger(TEXT));
            targetPosition.setUePositionResponseSpotBeamId(LocationDataSet.getJSONObject(UE_POSITION_RESPONSE_SPOT_BEAM_ID).getInteger(TEXT));

            mapper.insert(targetPosition);
            return targetPosition;
        } catch (Exception e) {
            log.error("TargetPositionServiceImpl handleStrXml Exception", e);
            return null;
        }
    }

    @Override
    public List<PositionVO> getPositionList(TargetPositionDTO qeuryDTO) {
        LambdaQueryWrapper<TargetPosition> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(TargetPosition::getCreateTime);
        Calendar calendar = Calendar.getInstance();
        Date eTime = new Date();
        calendar.setTime(eTime);
        calendar.add(Calendar.SECOND,-qeuryDTO.getTime());
        Date sTime = calendar.getTime();
        wrapper.between(TargetPosition::getCreateTime,sTime,eTime);
        if (qeuryDTO.getImsi() != null )wrapper.eq(TargetPosition::getImsi,qeuryDTO.getImsi());
        if (qeuryDTO.getSignalTempBcnid() != null )wrapper.eq(TargetPosition::getSignalTempBcnid,qeuryDTO.getSignalTempBcnid());
        wrapper.eq(StringUtils.isNotEmpty(qeuryDTO.getImei()),TargetPosition::getImei,qeuryDTO.getImei());
        List<TargetPosition> targetPositions = mapper.selectList(wrapper);

        return BeanUtils.copBeanList(targetPositions,PositionVO.class);
    }


    public List<TargetPosition> getPositionListByImsis(TargetPositionQueryDTO queryDTO){
        LambdaQueryWrapper<TargetPosition> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(Objects.nonNull(queryDTO.getImsiList()) && queryDTO.getImsiList().size() > 0,TargetPosition::getImsi,queryDTO.getImsiList());
        wrapper.in(Objects.nonNull(queryDTO.getImeiList()) && queryDTO.getImeiList().size() > 0,TargetPosition::getImei,queryDTO.getImeiList());
        wrapper.orderByDesc(TargetPosition::getStartTime);
        return this.baseMapper.selectList(wrapper);
    }
}
