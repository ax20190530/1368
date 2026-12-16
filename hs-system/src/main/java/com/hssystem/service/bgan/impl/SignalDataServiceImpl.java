package com.hssystem.service.bgan.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hssystem.common.redis.RedisCache;
import com.hssystem.dto.bgan.SignalDataQueryDTO;
import com.hssystem.dto.bgan.TimeQueryDTO;
import com.hssystem.mapper.bgan.SignalDataMapper;
import com.hssystem.model.bgan.SignalData;
import com.hssystem.service.bgan.*;
import com.hssystem.service.bganAttack.EstimateService;
import com.hssystem.utils.ConvertUtils;
import com.hssystem.utils.FastJsonUtil;
import com.hssystem.utils.StringUtils;
import com.hssystem.vo.bgan.ImeiBUserVO;
import com.hssystem.vo.bgan.ImsiBUserVO;
import com.hssystem.vo.bgan.SpotBeamConfVO;
import com.hssystem.vo.bgan.SpotBeamUserCountVO;
import com.hssystem.vo.sysUser.FreqUserNum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.time.DateUtils;
import org.apache.commons.lang3.time.FastDateFormat;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.hssystem.common.constant.LoggerConstants.SYS_USER;
import static com.hssystem.common.constant.RedisConstants.*;
import static com.hssystem.common.constant.SignalDataConstants.*;
import static com.hssystem.common.constant.SignalDataConstants.ORIGINAL_DATA;
import static com.hssystem.common.constant.XmlConstants.TEXT;
import static com.hssystem.utils.CommonUtils.mergeObjects;
import static com.hssystem.utils.ConvertUtils.IntegerToString;
import static com.hssystem.utils.ConvertUtils.LongToString;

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
public class SignalDataServiceImpl extends ServiceImpl<SignalDataMapper, SignalData> implements SignalDataService {

    Logger logger = LoggerFactory.getLogger(SYS_USER);

    @Resource
    private SignalDataMapper mapper;

    @Resource
    StrictControlService controlService;

    @Resource
    RedisCache redisCache;

    @Resource
    private SignalTypeService signalTypeService;

    @Resource
    private TargetInfoService targetInfoService;

    @Resource
    private EstimateService estimateService;
    @Resource
    private SpotBeamInfoService spotBeamInfoService;
    @Resource
    private SpotBeamConfService spotBeamConfService;

    public static Map<String, SignalData> signalDataMap = new HashMap<>();


    @Override
    public SignalData handleStrXml(String xmlString) {
        JSONObject xmlJson = FastJsonUtil.xmlToFastJson(xmlString);
        if (Objects.isNull(xmlJson)) return null;
        JSONObject UserSignalInfo = xmlJson.getJSONObject(USER_SIGNAL_INFO);
        if (Objects.isNull(UserSignalInfo)) return null;
        SignalData signalData = new SignalData();
        signalData.setSystemType(UserSignalInfo.getJSONObject(SYSTEM_TYPE).getString(TEXT));
        signalData.setSatelliteId(UserSignalInfo.getJSONObject(SATELLITE_ID).getInteger(TEXT));
        signalData.setModemNo(UserSignalInfo.getJSONObject(MODEM_NO).getInteger(TEXT));
        signalData.setUserId(UserSignalInfo.getJSONObject(USER_ID).getString(TEXT));
        signalData.setSerialnum(UserSignalInfo.getJSONObject(SERIAL_NUM).getInteger(TEXT));
        try {
            signalData.setStartTime(ConvertUtils.StringToLocalDateTime(UserSignalInfo.getJSONObject(START_TIME).getString(TEXT)));
        }catch (Exception e){
        }

        signalData.setLDownFreq(UserSignalInfo.getJSONObject(L_DOWN_FREQ).getString(TEXT));
        signalData.setLUpFreq(UserSignalInfo.getJSONObject(L_UP_FREQ).getString(TEXT));
        signalData.setCDownFreq(UserSignalInfo.getJSONObject(C_DOWN_FREQ).getInteger(TEXT));
        signalData.setCpolarity(UserSignalInfo.getJSONObject(C_POLARITY).getString(TEXT));
        signalData.setBearType(UserSignalInfo.getJSONObject(BEAR_TYPE).getInteger(TEXT));
        Integer sigType = UserSignalInfo.getJSONObject(SIG_TYPE).getInteger(TEXT);
        signalData.setSignalType(sigType);
        signalData.setCnDomainId(UserSignalInfo.getJSONObject(CN_DOMAIN_ID).getInteger(TEXT));
        signalData.setPublicKeyIndex(UserSignalInfo.getJSONObject(PUBLIC_KEY_INDEX).getInteger(TEXT));
        signalData.setPublicKey(UserSignalInfo.getJSONObject(PUBLIC_KEY).getString(TEXT));
        signalData.setRegisterRef(UserSignalInfo.getJSONObject(REGISTER_REF).getString(TEXT));
        signalData.setSignalBcnid(UserSignalInfo.getJSONObject(SIGNAL_B_CN_ID).getString(TEXT));
        signalData.setSignalTbcnid(UserSignalInfo.getJSONObject(SIGNAL_T_B_CN_ID).getString(TEXT));
        signalData.setUserBcnid(UserSignalInfo.getJSONObject(USER_B_CN_ID).getString(TEXT));
        signalData.setUserTbcnid(UserSignalInfo.getJSONObject(USER_T_B_CN_ID).getString(TEXT));
        Integer spotBeamId = UserSignalInfo.getJSONObject(SPOT_BEAM_ID).getInteger(TEXT);
        if (spotBeamId != null && spotBeamId == -1) spotBeamId = null;
        signalData.setSpotBeamId(spotBeamId);
        signalData.setNewSignalTbcnid(UserSignalInfo.getJSONObject(NEW_SIGNAL_T_B_CN_ID).getString(TEXT));
        signalData.setNewFwdFreq(UserSignalInfo.getJSONObject(NEW_FWD_FREQ).getInteger(TEXT));
        signalData.setNewFwdBearType(UserSignalInfo.getJSONObject(NEW_FWD_BEAR_TYPE).getString(TEXT));
        signalData.setNewRetBearType(UserSignalInfo.getJSONObject(NEW_RET_BEAR_TYPE).getString(TEXT));
        signalData.setNewSpotBeamType(UserSignalInfo.getJSONObject(NEW_SPOT_BEAM_TYPE).getInteger(TEXT));
        signalData.setNewSpotBeamId(UserSignalInfo.getJSONObject(NEW_SPOT_BEAM_ID).getInteger(TEXT));
        signalData.setCallDirection(UserSignalInfo.getJSONObject(CALL_DIRECTION).getInteger(TEXT));
        signalData.setUeClass(UserSignalInfo.getJSONObject(UE_CLASS).getInteger(TEXT));
        signalData.setRegisterCause(UserSignalInfo.getJSONObject(REGISTER_CAUSE).getInteger(TEXT));
        signalData.setCipherFlag(UserSignalInfo.getJSONObject(CIPHER_FLAG).getInteger(TEXT));
        signalData.setImsi(UserSignalInfo.getJSONObject(IMSI).getString(TEXT));
        if (StringUtils.isEmpty(signalData.getImsi())) signalData.setImsi(this.getImsiByTsp(signalData.getSignalTbcnid(), signalData.getSpotBeamId(), signalData.getPtmsi()));
        signalData.setTmsi(UserSignalInfo.getJSONObject(TMSI).getString(TEXT));
        signalData.setImei(UserSignalInfo.getJSONObject(IMEI).getString(TEXT));
        String imeisv = UserSignalInfo.getJSONObject(IMEISV).getString(TEXT);
        if (StringUtils.isNotEmpty(imeisv) && StringUtils.isEmpty(signalData.getImei()))
            signalData.setImei(imeisv.substring(0, imeisv.length() - 2));
        signalData.setImeisv(imeisv);
        signalData.setPtmsi(UserSignalInfo.getJSONObject(PTMSI).getString(TEXT));
        signalData.setLai(UserSignalInfo.getJSONObject(LAI).getString(TEXT));
        signalData.setRai(UserSignalInfo.getJSONObject(RAI).getString(TEXT));
        signalData.setCsCallType(UserSignalInfo.getJSONObject(CS_CALL_TYPE).getInteger(TEXT));
        signalData.setCallerNumber(UserSignalInfo.getJSONObject(CALLER_NUMBER).getString(TEXT));
        signalData.setCalledNumber(UserSignalInfo.getJSONObject(CALLED_NUMBER).getString(TEXT));
        signalData.setCallerSubAddr(UserSignalInfo.getJSONObject(CALLER_SUB_ADDR).getString(TEXT));
        signalData.setCalledSubAddr(UserSignalInfo.getJSONObject(CALLED_SUB_ADDR).getString(TEXT));
        signalData.setPdpAddress(UserSignalInfo.getJSONObject(PDP_ADDRESS).getString(TEXT));
        signalData.setPdcpHeaderComp(UserSignalInfo.getJSONObject(PDCP_HEADER_COMP).getInteger(TEXT));
        signalData.setLongitude(UserSignalInfo.getJSONObject(LONGITUDE).getDouble(TEXT));
        signalData.setLatitude(UserSignalInfo.getJSONObject(LATITUDE).getDouble(TEXT));
        signalData.setUserStatus(UserSignalInfo.getJSONObject(USER_STATUS).getInteger(TEXT));
        signalData.setSignalDirection(UserSignalInfo.getJSONObject(SIGNAL_DIRECTION).getInteger(TEXT));

        signalData.setImportanceLevel(controlService.verifyControl(signalData.getImsi(), signalData.getImei(), signalData.getCallerNumber(), signalData.getCalledNumber()));

        signalData.setStartValue(UserSignalInfo.getJSONObject(START_VALUE).getString(TEXT));
        signalData.setActivationTime(UserSignalInfo.getJSONObject(ACTIVATION_TIME).getInteger(TEXT));
        signalData.setProtInitNum(UserSignalInfo.getJSONObject(PROT_INIT_NUM).getInteger(TEXT));
        signalData.setIntegrityProtAlgo(UserSignalInfo.getJSONObject(INTEGRITY_PROT_ALGO).getInteger(TEXT));
        signalData.setCipheringAlgo(UserSignalInfo.getJSONObject(CIPHERING_ALGO).getInteger(TEXT));
        signalData.setAuthParaRand(UserSignalInfo.getJSONObject(AUTH_PARA_RAND).getString(TEXT));
        signalData.setAuthParaAutn(UserSignalInfo.getJSONObject(AUTH_PARA_AUTN).getString(TEXT));
        signalData.setCipherKeySn(UserSignalInfo.getJSONObject(CIPHER_KEY_SN).getString(TEXT));
        signalData.setAuthRespPara(UserSignalInfo.getJSONObject(AUTH_RESP_PARA).getString(TEXT));
        signalData.setCiphKeySeqNum(UserSignalInfo.getJSONObject(CIPH_KEY_SEQ_NUM).getInteger(TEXT));
        signalData.setUePositionResponseType(UserSignalInfo.getJSONObject(UE_POSITION_RESPONSE_TYPE).getInteger(TEXT));
        signalData.setUePositionResponseSpotBeamId(UserSignalInfo.getJSONObject(UE_POSITION_RESPONSE_SPOT_BEAM_ID).getInteger(TEXT));
        signalData.setOriginalData(UserSignalInfo.containsKey(ORIGINAL_DATA) ? UserSignalInfo.getJSONObject(ORIGINAL_DATA).getString(TEXT) : null);
        signalData.setCreateTime(new Date());
        if (StringUtils.isNotEmpty(signalData.getImsi()) && Objects.isNull(signalData.getUeClass())) {
            String ueStr = signalData.getImsi().substring(6, 9);
            if ("112".equals(ueStr)) signalData.setUeClass(12);
            if ("114".equals(ueStr)) signalData.setUeClass(14);
            if ("115".equals(ueStr)) signalData.setUeClass(13);
        }
        if (Objects.nonNull(sigType)) signalData.setSignalName(signalTypeService.getSignalTypeById(sigType));
        try {
            signalData = setBUserInfoBySignalData(signalData);
            handleSignalData(signalData);
            estimateService.estimateTaskSignalData(signalData);
            return signalData;
        } catch (Exception e) {
            log.error("SignalDataServiceImpl insert signalData: {}", signalData);
            log.error("SignalDataServiceImpl handleStrXml Exception", e);
            return null;
        }
    }

    /**
     * 统一查询条件
     *
     * @param queryDTO
     * @return
     */
    private LambdaQueryWrapper<SignalData> getQueryWrapper(SignalDataQueryDTO queryDTO) {
        LambdaQueryWrapper<SignalData> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(SignalData::getId);

        if (!StringUtils.isEmpty(queryDTO.getUserId())) wrapper.like(SignalData::getUserId, queryDTO.getUserId());

        // IMEI模糊查询
        if (!StringUtils.isEmpty(queryDTO.getImsi())) wrapper.like(SignalData::getImsi, queryDTO.getImsi());

        // IMSI号集合查询
//        wrapper.in(Objects.nonNull(queryDTO.getImsiList()) && queryDTO.getImsiList().size() > 0,
//                SignalData::getImsi, queryDTO.getImsiList());
        // IMEI模糊查询
        if (!StringUtils.isEmpty(queryDTO.getImei())) wrapper.like(SignalData::getImei, queryDTO.getImei());

        if (!StringUtils.isEmpty(queryDTO.getPdpAddress()))
            wrapper.like(SignalData::getPdpAddress, queryDTO.getPdpAddress());

        if (!StringUtils.isEmpty(queryDTO.getStartTime()) && !StringUtils.isEmpty(queryDTO.getEndTime())) {
            wrapper.ge(SignalData::getStartTime, queryDTO.getStartTime());
            wrapper.le(SignalData::getStartTime, queryDTO.getEndTime());
        }

        wrapper.in(Objects.nonNull(queryDTO.getSignalDirection()) && queryDTO.getSignalDirection().size() > 0, SignalData::getSignalDirection, queryDTO.getSignalDirection());

        // 查询号码
        if (!StringUtils.isEmpty(queryDTO.getCalledNumber()) || !StringUtils.isEmpty(queryDTO.getCallerNumber())) {
            wrapper.and(w -> w.like(SignalData::getCalledNumber, queryDTO.getCalledNumber()).or()
                    .like(SignalData::getCallerNumber, queryDTO.getCallerNumber()));
        }
        // 查询tbcnid
        if (Objects.nonNull(queryDTO.getTbcnidList()) && queryDTO.getTbcnidList().size() > 0) {
            wrapper.and(w -> w.in(SignalData::getSignalTbcnid, queryDTO.getTbcnidList()).or()
                    .in(SignalData::getUserTbcnid, queryDTO.getTbcnidList()));
        }

        // Ptmsi集合查询
        wrapper.in(Objects.nonNull(queryDTO.getPtmsiList()) && queryDTO.getPtmsiList().size() > 0,
                SignalData::getPtmsi, queryDTO.getPtmsiList());

        // 波束号集合查询
        wrapper.in(Objects.nonNull(queryDTO.getSpotBeamIdList()) && queryDTO.getSpotBeamIdList().size() > 0,
                SignalData::getSpotBeamId, queryDTO.getSpotBeamIdList());
        return wrapper;
    }

    @Override
    public IPage<SignalData> getSignalPage(SignalDataQueryDTO queryDTO) {
        if (queryDTO == null) return null;

        return mapper.selectPage(new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize()), getQueryWrapper(queryDTO));
    }

    /**
     * 查询IMSI分组集合
     *
     * @param queryDTO
     * @return
     */
    public List<String> selectImsiList(TimeQueryDTO queryDTO) {
        return baseMapper.selectImsiList(queryDTO);
    }

    /**
     * 查询波束号分组集合
     *
     * @param queryDTO
     * @return
     */
    public List<Integer> selectSpotBeamIdList(TimeQueryDTO queryDTO) {
        return baseMapper.selectSpotBeamIdList(queryDTO)
                .stream()
                .sorted()
                .collect(Collectors.toList());
    }

    @Override
    public List<SignalData> getSignalList() {
        List<SignalData> list = redisCache.getMultiCacheObject(REDIS_SIGNAL_DATA_LIST);
        if (StringUtils.isNull(list)) return new ArrayList<>();
        list = list.stream().filter(Objects::nonNull).collect(Collectors.toList());
        list.sort(Comparator.comparing(SignalData::getStartTime).reversed());
        return list;
    }

    @Override
    public List<SignalData> getSignalByImsi(String imsi) {
        if (StringUtils.isEmpty(imsi)) {
            return new ArrayList<>();
        }
        List<SignalData> list = this.getSignalList();
        if (list == null) return new ArrayList<>();
        return list.stream().filter(s -> imsi.equals(s.getImsi())).collect(Collectors.toList());
    }

    @Override
    public String getImsiByTsp(String signalTbcnid, Integer spotBeamId, String ptmsi) {
        Long sTime = new Date().getTime();
        if (StringUtils.isEmpty(signalTbcnid) && Objects.isNull(spotBeamId) && StringUtils.isEmpty(ptmsi)) return null;
        if ((StringUtils.isEmpty(signalTbcnid) || Objects.isNull(spotBeamId)) && StringUtils.isEmpty(ptmsi)) return null;
        List<SignalData> list = this.getSignalList();
        SignalData signalData = new SignalData();
        if (StringUtils.isNotEmpty(signalTbcnid) && Objects.nonNull(spotBeamId)) {
            signalData = list.stream().filter(s -> signalTbcnid.equals(s.getSignalTbcnid()) && spotBeamId.equals(s.getSpotBeamId()) && StringUtils.isNotEmpty(s.getImsi()))
                    .max(Comparator.comparing(SignalData::getStartTime))
                    .orElse(null);
            if (Objects.nonNull(signalData)) {
                Long eTime = new Date().getTime();
                logger.info("补充imsi{}耗时{}ms",signalData.getImsi(),eTime - sTime);
                return signalData.getImsi();
            }
        }
        if (StringUtils.isNotEmpty(ptmsi)) {
            signalData = list.stream().filter(s -> ptmsi.equals(s.getPtmsi()) && StringUtils.isNotEmpty(s.getImsi()))
                    .max(Comparator.comparing(SignalData::getStartTime))
                    .orElse(null);
        }
        if (Objects.nonNull(signalData)){
            Long eTime = new Date().getTime();
            logger.info("补充imsi{}耗时{}ms",signalData.getImsi(),eTime - sTime);
            return signalData.getImsi();
        }
        return null;
    }

    @Override
    public List<SignalData> getTargetList() {
        List<SignalData> list = redisCache.getMultiCacheObject(REDIS_TARGET_SIGNAL_DATA_LIST);
        if (Objects.isNull(list)) return new ArrayList<>();
        list = list.stream().filter(Objects::nonNull).filter(s -> Objects.nonNull(s.getStartTime())).collect(Collectors.toList());
        list.sort(Comparator.comparing(SignalData::getStartTime).reversed());
        return list;
    }

    @Override
    public SignalData getTargetInfoByUserId(String userId) {

        List<SignalData> targetList = this.getTargetList();
        for (SignalData signalData : targetList) {
            if (signalData.getUserId().equals(userId)) {
                //去Redis目标里获取信息
                signalData = setBUserInfoBySignalData(signalData);
                return signalData;
            }
        }
        return new SignalData();
    }

    @Override
    public List<SignalData> getTargetByImsi(String imsi) {
        List<SignalData> list = this.getTargetList();
        if (Objects.isNull(list)) return new ArrayList<>();
        return list.stream().filter(s -> imsi.equals(s.getImsi())).collect(Collectors.toList());
    }

    @Override
    public List<SpotBeamUserCountVO> getSpotBeamUserCount() {
        List<SpotBeamUserCountVO> spotBeamUserCountVOS = new ArrayList<>();

        SpotBeamConfVO spotBeamConf = spotBeamConfService.getSpotBeamConf();
        List<Integer> SpotBeamIdList = new ArrayList<>();
        if (Objects.nonNull(spotBeamConf.getNarrowSpotBeamId()) && spotBeamConf.getNarrowSpotBeamId().size() > 0) {
            SpotBeamIdList.addAll(spotBeamConf.getNarrowSpotBeamId());
        }
        if (Objects.nonNull(spotBeamConf.getRegionalSpotBeamId()) && spotBeamConf.getRegionalSpotBeamId().size() > 0) {
            SpotBeamIdList.addAll(spotBeamConf.getRegionalSpotBeamId());
        }
        if (SpotBeamIdList.size() == 0) {
            return spotBeamUserCountVOS;
        }

        // 目标集合
        List<SignalData> targetList = this.getTargetList();
        if (Objects.isNull(targetList) || targetList.size() == 0) {
            return spotBeamUserCountVOS;
        }

        // 过滤为空的数据
        targetList = targetList.stream()
                .filter(item -> StringUtils.isNotEmpty(item.getSpotBeamId()))
                .filter(item -> SpotBeamIdList.contains(item.getSpotBeamId()))
                .filter(item -> StringUtils.isNotEmpty(item.getUserId())).collect(Collectors.toList());

        if (Objects.isNull(targetList) || targetList.size() == 0) {
            return spotBeamUserCountVOS;
        }

        // 处理上、下行频率多个问题，并根据配置过滤当前波束
        targetList = targetList.stream().map(item -> {
            if (StringUtils.isNotEmpty(item.getLDownFreq())) {
                // 取最后一个频率
                String[] split = item.getLDownFreq().split(",");
                item.setLDownFreq(split[split.length - 1]);
            }
            if (StringUtils.isNotEmpty(item.getLUpFreq())) {
                // 取最后一个频率
                String[] split = item.getLUpFreq().split(",");
                item.setLUpFreq(split[split.length - 1]);
            }
            return item;
        }).collect(Collectors.toList());

        Map<Integer, List<SignalData>> SpotBeamIdMap = targetList.stream().collect(Collectors.groupingBy(item -> item.getSpotBeamId()));

        SpotBeamIdMap.forEach((stopBeam, v) -> {

            SpotBeamUserCountVO spotBeamUserCountVO = new SpotBeamUserCountVO();
            spotBeamUserCountVO.setSpotBeamId(stopBeam);

            // 前向频率用户数集合
            List<FreqUserNum> freqUserNums = new ArrayList<>();
            Map<String, Set<String>> lDownFreqUserMap = v.stream()
                    .filter(item -> StringUtils.isNotEmpty(item.getLDownFreq()))
                    .collect(Collectors.groupingBy(SignalData::getLDownFreq, Collectors.mapping(SignalData::getUserId, Collectors.toSet())));
            lDownFreqUserMap.forEach((k, userSet) -> {
                FreqUserNum freqUserNum = new FreqUserNum();
                freqUserNum.setFreq(k);
                freqUserNum.setType("前向");
                freqUserNum.setUserNum(userSet.size());
                freqUserNums.add(freqUserNum);
            });

            // 反向频率用户数集合
            Map<String, Set<String>> lUpFrequserMap = v.stream()
                    .filter(item -> StringUtils.isNotEmpty(item.getLUpFreq()))
                    .collect(Collectors.groupingBy(SignalData::getLUpFreq, Collectors.mapping(SignalData::getUserId, Collectors.toSet())));
            lUpFrequserMap.forEach((k, userSet) -> {
                FreqUserNum freqUserNum = new FreqUserNum();
                freqUserNum.setFreq(k);
                freqUserNum.setType("反向");
                freqUserNum.setUserNum(userSet.size());
                freqUserNums.add(freqUserNum);
            });
            spotBeamUserCountVO.setFreqUserNums(freqUserNums);
            spotBeamUserCountVOS.add(spotBeamUserCountVO);
        });


        // TODO 信令数据区分有无IMSI号
        // 1、存在IMSI,不同imsi号为一个用户
        // 2、不存在IMSI,不同userId为一个用户
        // 3、userId相同的两条数据，一条存在IMSI,一条不存在IMSI,为两个用户
        //(修改3、优先级为最高，出现一致的视为一个用户)


        return spotBeamUserCountVOS;
    }


    private void handleTargetInfo(SignalData signalData, String sid) {
        List<SignalData> list = getTargetList();
        String nrKey = REDIS_TARGET_SIGNAL_DATA_LIST.concat(REDIS_COLON).concat(sid);
        if (list.size() == 0) {
            redisCache.setCacheObject(nrKey, signalData, REDIS_TARGET_SIGNAL_DATA_LIST_DURATION, TimeUnit.MINUTES);
            return;
        }
        if (StringUtils.isNotEmpty(signalData.getImsi())) {
//            SignalData uoData = list.stream().filter(s -> StringUtils.isNotNull(s.getUserId()) && s.getUserId().equals(signalData.getUserId())).findFirst().orElse(null);
//            if (Objects.nonNull(uoData)) {
//                String uoKey = REDIS_TARGET_SIGNAL_DATA_LIST.concat(REDIS_COLON).concat(IntegerToString(uoData.getId()));
//                redisCache.deleteObject(uoKey);
//                SignalData mData = mergeObjects(uoData, signalData);
//                redisCache.setCacheObject(nrKey, mData, REDIS_TARGET_SIGNAL_DATA_LIST_DURATION, TimeUnit.MINUTES);
//                return;
//            }
            SignalData oData = list.stream().filter(s -> StringUtils.isNotNull(s.getImsi()) && s.getImsi().equals(signalData.getImsi())).findFirst().orElse(null);
            if (StringUtils.isNull(oData)) redisCache.setCacheObject(nrKey, signalData, REDIS_TARGET_SIGNAL_DATA_LIST_DURATION, TimeUnit.MINUTES);
            else {
                String orKey = REDIS_TARGET_SIGNAL_DATA_LIST.concat(REDIS_COLON).concat(LongToString(oData.getId()));
                redisCache.deleteObject(orKey);
                SignalData mData = mergeObjects(oData, signalData);
                redisCache.setCacheObject(nrKey, mData, REDIS_TARGET_SIGNAL_DATA_LIST_DURATION, TimeUnit.MINUTES);
            }
        } else {
            SignalData oData = list.stream().filter(s -> StringUtils.isNotNull(s.getUserId()) && s.getUserId().equals(signalData.getUserId())).findFirst().orElse(null);
            if (StringUtils.isNull(oData)) redisCache.setCacheObject(nrKey, signalData, REDIS_TARGET_SIGNAL_DATA_LIST_DURATION, TimeUnit.MINUTES);
            else {
                String orKey = REDIS_TARGET_SIGNAL_DATA_LIST.concat(REDIS_COLON).concat(LongToString(oData.getId()));
                redisCache.deleteObject(orKey);
                SignalData mData = mergeObjects(oData, signalData);
                redisCache.setCacheObject(nrKey, mData, REDIS_TARGET_SIGNAL_DATA_LIST_DURATION, TimeUnit.MINUTES);
            }
        }
    }

    private void handleSignalData(SignalData signalData) {
        if (signalData == null) return;
        mapper.insert(signalData);
        String sid = LongToString(signalData.getId());
        if (StringUtils.isNull(sid)) return;
        redisCache.setCacheObject(REDIS_SIGNAL_DATA_LIST.concat(REDIS_COLON).concat(sid), signalData, REDIS_SIGNAL_DATA_LIST_DURATION, TimeUnit.MINUTES);
        handleTargetInfo(signalData, sid);
        setSignalDataMap(signalData);
    }

    public static void setSignalDataMap(SignalData signalData) {
        synchronized (signalDataMap) {
            signalDataMap.put(signalData.getUserId(), signalData);
        }
    }

    public static Map<String, SignalData> getAndClearSignalDataMap() {
        Map<String, SignalData> newSignalDataMap = new HashMap<>(signalDataMap);
        synchronized (signalDataMap) {
            signalDataMap.clear();
        }
        return newSignalDataMap;
    }

    public SignalData setBUserInfoBySignalData(SignalData signalData) {
        List<ImsiBUserVO> imsiBUserVOS = redisCache.getCacheList(IMSI_USER_INFO);
        List<ImeiBUserVO> imeiBUserVOS = redisCache.getCacheList(IMEI_USER_INFO);

        if (signalData.getImsi() != null && Objects.nonNull(imsiBUserVOS)) {
            Map<String, ImsiBUserVO> collect = imsiBUserVOS.stream().collect(Collectors.toMap(ImsiBUserVO::getImsi, Function.identity()));
            ImsiBUserVO imsiBUserVO = collect.get(signalData.getImsi());
            if (Objects.nonNull(imsiBUserVO)) {
                signalData.setBUserName(imsiBUserVO.getBUserName());
                signalData.setBUserDescription(imsiBUserVO.getBUserDescription());
                signalData.setBUserCountry(imsiBUserVO.getBUserCountry());
            }
        } else if (signalData.getImei() != null && Objects.nonNull(imeiBUserVOS)) {
            Map<String, ImeiBUserVO> collect = imeiBUserVOS.stream().collect(Collectors.toMap(ImeiBUserVO::getImei, Function.identity()));
            ImeiBUserVO imeiBUserVO = collect.get(signalData.getImei());
            if (Objects.nonNull(imeiBUserVO)) {
                signalData.setBUserName(imeiBUserVO.getBUserName());
                signalData.setBUserDescription(imeiBUserVO.getBUserDescription());
                signalData.setBUserCountry(imeiBUserVO.getBUserCountry());
            }
        }

        return signalData;
    }


}
