package com.hssystem.common.task;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.hssystem.common.constant.ConfigKeyConstants;
import com.hssystem.common.constant.KafkaConstants;
import com.hssystem.common.constant.RedisConstants;
import com.hssystem.common.constant.RunnerConstants;
import com.hssystem.common.constant.WebSocketConstant;
import com.hssystem.common.kafka.model.KafkaRunnerStatus;
import com.hssystem.common.redis.RedisCache;
import com.hssystem.dto.bgan.SpotBeamInfoDTO;
import com.hssystem.mapper.bgan.AudioMapper;
import com.hssystem.mapper.bgan.BDeviceInfoMapper;
import com.hssystem.mapper.bgan.BUserInfoMapper;
import com.hssystem.mapper.bgan.SignalDataMapper;
import com.hssystem.mapper.bgan.SimCardInfoMapper;
import com.hssystem.mapper.bganAttack.AttackChannelMapper;
import com.hssystem.mapper.bganAttack.AttackRunnerMapper;
import com.hssystem.mapper.bganAttack.TaskMapper;
import com.hssystem.mapper.bganAttack.TxSignalDataMapper;
import com.hssystem.model.bgan.Audio;
import com.hssystem.model.bgan.BDeviceInfo;
import com.hssystem.model.bgan.BUserInfo;
import com.hssystem.model.bgan.MessageView;
import com.hssystem.model.bgan.SignalData;
import com.hssystem.model.bgan.SimCardInfo;
import com.hssystem.model.bgan.SpotBeamInfo;
import com.hssystem.model.bganAttack.AdsorbUser;
import com.hssystem.model.bganAttack.AttackChannel;
import com.hssystem.model.bganAttack.AttackRunner;
import com.hssystem.model.bganAttack.Task;
import com.hssystem.model.bganAttack.TxSignalData;
import com.hssystem.model.sysUser.SysFpgaChannelConfig;
import com.hssystem.service.bgan.SpotBeamConfService;
import com.hssystem.service.bgan.SpotBeamInfoService;
import com.hssystem.service.sysUser.SysConfigService;
import com.hssystem.service.sysUser.SysFpgaChannelConfigService;
import com.hssystem.vo.bgan.SpotBeamConfVO;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

import javax.annotation.PreDestroy;
import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Random;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

import static com.hssystem.common.constant.RedisConstants.REDIS_COLON;
import static com.hssystem.common.constant.TaskConstants.CHANNEL_STATUS;
import static com.hssystem.common.constant.TaskConstants.TX_SIGNAL_DATA;
import static com.hssystem.common.ws.WsServerEndpoint.sendJsonToString;
import static com.hssystem.common.ws.WsServerEndpoint.sendStringMessageAll;
import static com.hssystem.common.ws.WsServerEndpoint.sendStringMessageByTopic;

/**
 * 模拟数据任务：在无真实 Kafka 上报时，构造 控守通道 / 实时信令 / 实时报文 / 目标态势 数据。
 * <p>
 * 完全按真实链路的数据格式写入 Redis 并通过 WebSocket 推送，不写 MySQL：
 * 1. 控守通道：0x61 推送到 channelInfoList 主题，同时写 COMMAND_CHANNEL_INFO 缓存
 * 2. 实时信令 + 目标态势：0x10 推送到 other 主题，同时写 SIGNAL_DATA_LIST / TARGET_SIGNAL_DATA_LIST 缓存
 * 3. 实时报文：0x21/0x22/0x23 推送到 other 主题，同时写 MESSAGE_DATA_LIST 缓存
 * <p>
 * 开关：application.yml 中 hssystem.mock.enabled = true
 */
@Component
@Slf4j
public class MockDataTask implements ApplicationListener<ApplicationReadyEvent> {

    /**
     * 造数开关
     */
    @Value("${hssystem.mock.enabled:false}")
    private boolean mockEnabled;

    @Resource
    private RedisCache redisCache;

    @Resource
    private SysConfigService sysConfigService;

    @Resource
    private SysFpgaChannelConfigService fpgaChannelConfigService;

    @Resource
    private SpotBeamConfService spotBeamConfService;

    @Resource
    private SpotBeamInfoService spotBeamInfoService;

    @Resource
    private TaskMapper taskMapper;

    @Resource
    private TxSignalDataMapper txSignalDataMapper;

    @Resource
    private AttackChannelMapper attackChannelMapper;

    @Resource
    private AttackRunnerMapper attackRunnerMapper;

    @Resource
    private SignalDataMapper signalDataMapper;

    @Resource
    private AudioMapper audioMapper;

    @Resource
    private BUserInfoMapper bUserInfoMapper;

    @Resource
    private SimCardInfoMapper simCardInfoMapper;

    @Resource
    private BDeviceInfoMapper bDeviceInfoMapper;

    // 模式Ⅰ攻击通道数据
    private final JSONArray mode1Channels = new JSONArray();

    private int mode1SignalCursor = 0;

    // 模式Ⅰ行动过程实时信令ID
    private final AtomicLong processSignalId = new AtomicLong(900000000000L);

    // 信令（目标态势）推送间隔
    private static final int SIGNAL_PERIOD_SECONDS = 2;
    // 报文推送间隔
    private static final int MESSAGE_PERIOD_SECONDS = 4;
    // 控守通道推送间隔
    private static final int CHANNEL_PERIOD_SECONDS = 3;
    // 单次信令推送条数
    private static final int SIGNAL_BATCH_SIZE = 2;
    // 地图上“未知（黄色）”目标数量
    private static final int UNKNOWN_TARGET_COUNT = 150;
    // 未知目标缓存刷新间隔（缓存10分钟过期，需定期续期）
    private static final int UNKNOWN_TARGET_PERIOD_SECONDS = 60;

    private static final DateTimeFormatter UTC_TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // 信令类型编码，取自信号类型字典（注册、建链、建链确认、释放、直接传送等）
    private static final Integer[] SIGNAL_TYPES = {2, 7, 8, 9, 10, 15, 20, 21, 22, 23};
    // 信令英文名，前端行动过程英文模式展示
    private static final String[] SIGNAL_NAMES = {"REGISTER", "SETUP", "SETUP_ACK", "RELEASE", "RELEASE_ACK",
            "REGISTER_COMPLETE", "DIRECT_TRANSFER", "UL_TRANSFER", "DL_TRANSFER", "SECURITY_MODE"};
    // 报文业务类型编码，取自业务类型字典
    private static final Integer[] SERVICE_CODES = {1, 2, 5, 6, 7};
    // 终端状态：0 注册 1 短消息 2 话音 3 上网 4 待机 5 断连
    private static final String[] USER_STATUS_LABELS = {"注册", "短消息", "话音", "上网", "待机", "断连"};
    // 终端类型编码，取自终端类型字典
    private static final Integer[] UE_CLASSES = {12, 4, 14, 5, 8, 13};

    private ScheduledExecutorService scheduler;

    private final Random random = new Random();

    private final AtomicLong signalIdSeed = new AtomicLong(System.currentTimeMillis() % 100000000L);

    private final AtomicLong messageIdSeed = new AtomicLong(System.currentTimeMillis() % 100000000L);

    private final AtomicLong fileNoSeed = new AtomicLong(1);

    // 报文序列化（与 KafkaConsumer 保持一致，避免时间字段序列化差异）
    private final ObjectMapper jsonMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    // 模拟目标池，保证 imsi/imei 稳定，目标态势才能按用户合并
    private final List<TargetProfile> targets = buildTargets();

    private int targetCursor = 0;

    private int messageCursor = 0;

    private int signalCursor = 0;

    // 控守通道配置缓存
    private List<ChannelDef> channelDefs;

    private long channelDefsTime = 0L;

    // 控守波束中心点缓存（地图上的模拟目标落在波束内）
    private List<BeamPoint> beamPoints;

    private long beamPointsTime = 0L;

    @Override
    public void onApplicationEvent(ApplicationReadyEvent event) {
        if (!mockEnabled) {
            log.info("模拟数据任务未开启（hssystem.mock.enabled=false）");
            return;
        }
        scheduler = Executors.newScheduledThreadPool(8);
        scheduler.scheduleAtFixedRate(this::safeMockSignal, 2, SIGNAL_PERIOD_SECONDS, TimeUnit.SECONDS);
        scheduler.scheduleAtFixedRate(this::safeMockMessage, 3, MESSAGE_PERIOD_SECONDS, TimeUnit.SECONDS);
        scheduler.scheduleAtFixedRate(this::safeMockChannel, 1, CHANNEL_PERIOD_SECONDS, TimeUnit.SECONDS);
        scheduler.scheduleAtFixedRate(this::safeMockUnknownTargets, 1, UNKNOWN_TARGET_PERIOD_SECONDS, TimeUnit.SECONDS);
        // 行动控制（模式Ⅱ）页面数据
        scheduler.scheduleAtFixedRate(this::safeMockAttackTasks, 1, 300, TimeUnit.SECONDS);
        scheduler.scheduleAtFixedRate(this::safeMockAdsorbUsers, 1, 20, TimeUnit.SECONDS);
        scheduler.scheduleAtFixedRate(this::safeMockSystemSignals, 2, 20, TimeUnit.SECONDS);
        scheduler.scheduleAtFixedRate(this::safeMockAttackMode, 2, 3, TimeUnit.SECONDS);
        // 行动模块（系统信号生成模式）启停状态
        scheduler.scheduleAtFixedRate(this::safeMockRunner, 1, 3, TimeUnit.SECONDS);
        // 行动控制（模式Ⅰ）页面数据
        scheduler.scheduleAtFixedRate(this::safeMockMode1, 2, 2, TimeUnit.SECONDS);
        // 综合阅览（信号/报文/目标）页面数据
        safeMockNewspaperData();
        log.info("模拟数据任务已启动：控守通道{}s，实时信令/目标态势{}s，实时报文{}s，未知目标{}s",
                CHANNEL_PERIOD_SECONDS, SIGNAL_PERIOD_SECONDS, MESSAGE_PERIOD_SECONDS, UNKNOWN_TARGET_PERIOD_SECONDS);
    }

    @PreDestroy
    public void stop() {
        if (scheduler == null) return;
        scheduler.shutdownNow();
        log.info("模拟数据任务已停止");
    }

    /* ---------------- 实时信令 + 目标态势 ---------------- */

    private void safeMockSignal() {
        try {
            mockSignal();
        } catch (Exception e) {
            log.error("模拟信令数据异常", e);
        }
    }

    private void mockSignal() {
        if (targets.isEmpty()) return;
        for (int i = 0; i < SIGNAL_BATCH_SIZE; i++) {
            TargetProfile profile = targets.get(targetCursor % targets.size());
            targetCursor++;
            SignalData signalData = buildSignal(profile);
            String sid = String.valueOf(signalData.getId());
            redisCache.setCacheObject(RedisConstants.REDIS_SIGNAL_DATA_LIST.concat(REDIS_COLON).concat(sid),
                    signalData, RedisConstants.REDIS_SIGNAL_DATA_LIST_DURATION, TimeUnit.MINUTES);
            // 目标态势按用户维度只保留最新一条
            redisCache.setCacheObject(RedisConstants.REDIS_TARGET_SIGNAL_DATA_LIST.concat(REDIS_COLON).concat(profile.getUserId()),
                    signalData, RedisConstants.REDIS_TARGET_SIGNAL_DATA_LIST_DURATION, TimeUnit.MINUTES);
            sendStringMessageAll(sendJsonToString(KafkaConstants.SIGNAL_DATA, signalData, null, null), false);
        }
        signalCursor++;
    }

    private SignalData buildSignal(TargetProfile profile) {
        SignalData data = new SignalData();
        data.setId(signalIdSeed.incrementAndGet());
        data.setUserId(profile.getUserId());
        data.setSystemType("B");
        data.setSatelliteId(profile.getSatelliteId());
        data.setModemNo(1);
        data.setSerialnum(random.nextInt(0xFFFF));
        // 前端按 UTC 时间展示并转本地时区，这里统一生成 UTC 时间
        data.setStartTime(LocalDateTime.now(ZoneOffset.UTC).withNano(0));
        data.setCreateTime(new Date());
        data.setLDownFreq(profile.getLDownFreq());
        data.setLUpFreq(profile.getLUpFreq());
        data.setSignalType(SIGNAL_TYPES[signalCursor % SIGNAL_TYPES.length]);
        data.setSignalDirection(signalCursor % 2);
        data.setSignalTbcnid(profile.getSignalTbcnid());
        data.setUserTbcnid(profile.getUserTbcnid());
        data.setSignalBcnid(profile.getSignalBcnid());
        data.setUserBcnid(profile.getUserBcnid());
        data.setImsi(profile.getImsi());
        data.setImei(profile.getImei());
        data.setImeisv(profile.getImei() + "01");
        data.setPtmsi(profile.getPtmsi());
        data.setTmsi(profile.getPtmsi());
        data.setUeClass(profile.getUeClass());
        data.setCipherFlag(signalCursor % 2);
        data.setUserStatus(signalCursor % USER_STATUS_LABELS.length);
        data.setCallerNumber(profile.getCallerNumber());
        data.setCalledNumber(profile.getCalledNumber());
        data.setPdpAddress(profile.getPdpAddress());
        data.setImportanceLevel(0);
        data.setRegisterCause(0);
        data.setCallDirection(0);
        data.setCnDomainId(1);
        // 目标落在控守波束内，位置做小范围漂移，地图上能看到目标移动
        BeamPoint beam = pickBeam();
        data.setSpotBeamId(beam != null ? beam.getSpotBeamId() : profile.getSpotBeamId());
        double baseLon = beam != null ? beam.getLongitude() : profile.getLongitude();
        double baseLat = beam != null ? beam.getLatitude() : profile.getLatitude();
        data.setLongitude(round6(baseLon + (random.nextDouble() - 0.5) * 0.04));
        data.setLatitude(round6(baseLat + (random.nextDouble() - 0.5) * 0.04));
        data.setBUserName(profile.getUserName());
        data.setBUserDescription("模拟目标");
        data.setBUserCountry("中国");
        // 前端表格直接展示的中文状态与位置
        data.setStatusLabel(USER_STATUS_LABELS[data.getUserStatus()]);
        data.setPosition(String.format("东经%.4f° 北纬%.4f°", data.getLongitude(), data.getLatitude()));
        return data;
    }

    /* ---------------- 实时报文 ---------------- */

    private void safeMockMessage() {
        try {
            mockMessage();
        } catch (Exception e) {
            log.error("模拟报文数据异常", e);
        }
    }

    private void mockMessage() throws Exception {
        if (targets.isEmpty()) return;
        TargetProfile profile = targets.get(messageCursor % targets.size());
        messageCursor++;
        Integer serviceCode = SERVICE_CODES[messageCursor % SERVICE_CODES.length];

        MessageView message = new MessageView();
        long id = messageIdSeed.incrementAndGet();
        message.setId(id);
        message.setFileNo("SIM" + System.currentTimeMillis() + String.format("%03d", fileNoSeed.incrementAndGet() % 1000));
        message.setSystemType("B");
        message.setSatelliteId(profile.getSatelliteId());
        message.setModeNo("1");
        message.setLDownFreq(profile.getLDownFreq());
        message.setLUpFreq(profile.getLUpFreq());
        message.setRegisterRef(profile.getSignalBcnid());
        message.setSignalBcnid(profile.getSignalBcnid());
        message.setSignalTbcnid(profile.getSignalTbcnid());
        message.setUserBcnid(profile.getUserBcnid());
        message.setUserTbcnid(profile.getUserTbcnid());
        BeamPoint beam = pickBeam();
        message.setSpotBeamId(beam != null ? beam.getSpotBeamId() : profile.getSpotBeamId());
        message.setServiceType(serviceCode == 5 ? 2 : 1);
        message.setServiceCode(serviceCode);
        message.setCallDirection(0);
        message.setUeClassId(profile.getUeClass());
        message.setCipheringFlag(messageCursor % 2);
        message.setImsi(profile.getImsi());
        message.setImei(profile.getImei());
        message.setImeisv(profile.getImei() + "01");
        message.setTmsi(profile.getPtmsi());
        message.setPtmsi(profile.getPtmsi());
        message.setCallerNumber(profile.getCallerNumber());
        message.setCalledNumber(profile.getCalledNumber());
        message.setPdpAddress(profile.getPdpAddress());
        message.setImportanceLevel(0);
        message.setLongitude(round6(beam != null ? beam.getLongitude() + (random.nextDouble() - 0.5) * 0.04 : profile.getLongitude()));
        message.setLatitude(round6(beam != null ? beam.getLatitude() + (random.nextDouble() - 0.5) * 0.04 : profile.getLatitude()));
        LocalDateTime start = LocalDateTime.now(ZoneOffset.UTC).minusSeconds(random.nextInt(120));
        message.setStartTime(start.format(UTC_TIME_FORMAT));
        message.setEndTime(start.plusSeconds(10 + random.nextInt(60)).format(UTC_TIME_FORMAT));
        message.setCreateTime(new Date());
        message.setFileType(0);
        message.setCallEndWay("X");
        message.setVoiceDuration(10 + random.nextInt(60));

        redisCache.setCacheObject(RedisConstants.REDIS_MESSAGE_DATA_LIST.concat(REDIS_COLON).concat(message.getFileNo()),
                message, RedisConstants.REDIS_MESSAGE_DATA_LIST_DURATION, TimeUnit.MINUTES);

        // 与真实链路一致：整份缓存报文一起下发，前端直接覆盖列表
        List<MessageView> list = redisCache.getMultiCacheObject(RedisConstants.REDIS_MESSAGE_DATA_LIST);
        Integer payloadType = messagePayloadType(serviceCode);
        sendStringMessageAll(sendJsonToString(payloadType, jsonMapper.writeValueAsString(list), null, null), false);
    }

    /**
     * 业务类型 -> WebSocket 报文编码
     */
    private Integer messagePayloadType(Integer serviceCode) {
        if (serviceCode != null && serviceCode == 5) return KafkaConstants.GROUPING_SERVICE;
        if (serviceCode != null && (serviceCode == 6 || serviceCode == 7)) return KafkaConstants.MESSAGE_SERVICE;
        return KafkaConstants.VOICE_SERVICE;
    }

    /* ---------------- 地图未知（黄色）目标 ---------------- */

    private void safeMockUnknownTargets() {
        try {
            mockUnknownTargets();
        } catch (Exception e) {
            log.error("模拟未知目标数据异常", e);
        }
    }

    /**
     * 生成大量无经纬度的目标：前端会把这类目标在波束覆盖范围内随机布点并显示为黄色，
     * 只写目标缓存供地图轮询，不推 WebSocket，避免刷爆实时信令表
     */
    private void mockUnknownTargets() {
        List<BeamPoint> beams = getBeamPoints();
        LocalDateTime utcNow = LocalDateTime.now(ZoneOffset.UTC).withNano(0);
        Date createTime = new Date();
        for (int i = 0; i < UNKNOWN_TARGET_COUNT; i++) {
            String seq = String.format("%06d", 900001 + i);
            SignalData data = new SignalData();
            data.setId(signalIdSeed.incrementAndGet());
            data.setUserId("M" + seq);
            data.setImsi("23418" + seq + "0000");
            data.setImei("86510" + seq + "0000");
            data.setImeisv("86510" + seq + "000001");
            data.setPtmsi(String.format("%08X", 0x9000 + i));
            data.setTmsi(String.format("%08X", 0x9000 + i));
            data.setSignalBcnid("MB" + seq);
            data.setSignalTbcnid("MS" + seq);
            data.setUserBcnid("MUB" + seq);
            data.setUserTbcnid("MUS" + seq);
            data.setCallerNumber("0086138" + seq);
            data.setPdpAddress("10.20." + (i % 250) + ".11");
            data.setSpotBeamId(beams.isEmpty() ? 1 + (i % 8) : beams.get(i % beams.size()).getSpotBeamId());
            data.setSatelliteId(18 + (i % 3));
            data.setUeClass(UE_CLASSES[i % UE_CLASSES.length]);
            data.setLDownFreq(String.valueOf(1626500000L + i * 1000L));
            data.setLUpFreq(String.valueOf(1545000000L + i * 1000L));
            data.setSystemType("B");
            data.setModemNo(1);
            data.setStartTime(utcNow);
            data.setCreateTime(createTime);
            data.setUserStatus(4);
            data.setStatusLabel("未知");
            data.setImportanceLevel(0);
            // 不设置经纬度，前端按“未知目标”黄色样式在波束内随机布点
            redisCache.setCacheObject(RedisConstants.REDIS_TARGET_SIGNAL_DATA_LIST.concat(REDIS_COLON).concat(data.getUserId()),
                    data, RedisConstants.REDIS_TARGET_SIGNAL_DATA_LIST_DURATION, TimeUnit.MINUTES);
        }
    }

    /* ---------------- 控守通道 ---------------- */

    private void safeMockChannel() {
        try {
            mockChannel();
        } catch (Exception e) {
            log.error("模拟控守通道数据异常", e);
        }
    }

    private void mockChannel() throws Exception {
        JSONArray channelList = buildChannelList();
        JSONObject sendMap = new JSONObject(true);
        sendMap.put("channelList", channelList);
        sendMap.put("utcDate", LocalDateTime.now(ZoneOffset.UTC).format(UTC_TIME_FORMAT));

        redisCache.setCacheObject(RedisConstants.COMMAND_CHANNEL_INFO, channelList.toJSONString(), 30, TimeUnit.SECONDS);
        sendStringMessageByTopic(WebSocketConstant.CHANNEL_INFO_LIST,
                sendJsonToString(KafkaConstants.CONTROL_LIST, jsonMapper.writeValueAsString(sendMap), null, null));
    }

    /**
     * 按 FPGA 通道配置生成每个通道的实时状态，通道号顺序与前端一致
     */
    private JSONArray buildChannelList() {
        JSONArray list = new JSONArray();
        int channalNo = 0;
        for (ChannelDef def : getChannelDefs()) {
            for (int i = 0; i < def.getCount(); i++, channalNo++) {
                Integer bearType = bearTypeOf(def.getType(), i);
                // 返向SBB/HDR/频谱分析等不展示实时状态，只占用通道号
                if (bearType == null) continue;
                boolean forward = "Global".equals(def.getType()) || "FwdRegion".equals(def.getType())
                        || "FwdNarrow".equals(def.getType());
                long baseFreq = forward ? 1525000000L : 1626500000L;
                int step = 50000 + random.nextInt(10) * 50000;
                JSONObject item = new JSONObject(true);
                item.put("channalNo", channalNo);
                item.put("bearType", bearType);
                item.put("frequency", (int) (baseFreq + (i % 60) * 100000L + step));
                item.put("daopu", 0);
                item.put("gain", 20 + random.nextInt(60));
                item.put("ADChannalNo", channalNo + 1);
                item.put("beamId", 1 + random.nextInt(8));
                item.put("spotBeamId", 1 + random.nextInt(8));
                item.put("priority", 1);
                item.put("sigAmp", -30 - random.nextInt(40) + round2(random.nextDouble()));
                item.put("errBitRate", round8(random.nextDouble() * 9 * Math.pow(10, -7)));
                item.put("errFECRate", round8(random.nextDouble() * 9 * Math.pow(10, -6)));
                item.put("fecNum", 100000 + random.nextInt(900000));
                list.add(item);
            }
        }
        return list;
    }

    /**
     * 通道类型 -> 前端载荷类型ID（与前端 bearTypeUtil 保持一致）
     */
    private Integer bearTypeOf(String type, int index) {
        if (type == null) return null;
        switch (type) {
            case "Global":
                return 12;
            case "FwdRegion":
                return 13;
            case "FwdNarrow":
                return 15;
            case "RetRegion":
                return 0;
            case "RetNarrow":
                return 1 + (index % 11);
            default:
                return null;
        }
    }

    /**
     * 读取 FPGA 通道配置（与前端取数逻辑一致：取已启用配置），30秒缓存；读取失败时使用默认配置
     */
    private List<ChannelDef> getChannelDefs() {
        long now = System.currentTimeMillis();
        if (channelDefs != null && now - channelDefsTime < 30 * 1000L) return channelDefs;
        List<ChannelDef> defs = new ArrayList<>();
        try {
            String fpgaProcessInfo = null;
            List<SysFpgaChannelConfig> configs = fpgaChannelConfigService.selectList();
            if (configs != null) {
                // 前端按顺序覆盖，取最后一个启用的配置
                for (SysFpgaChannelConfig config : configs) {
                    if (config.getIsUse() != null && config.getIsUse() == 1 && config.getFpgaProcessInfo() != null) {
                        fpgaProcessInfo = config.getFpgaProcessInfo();
                    }
                }
            }
            if (fpgaProcessInfo == null) fpgaProcessInfo = sysConfigService.getValue(ConfigKeyConstants.FPGA_CHANNEL_KEY);
            if (fpgaProcessInfo != null) {
                JSONObject json = JSONObject.parseObject(fpgaProcessInfo);
                JSONArray array = json.getJSONArray("channelList");
                if (array != null) {
                    for (int i = 0; i < array.size(); i++) {
                        JSONObject item = array.getJSONObject(i);
                        ChannelDef def = new ChannelDef();
                        def.setType(item.getString("type"));
                        def.setCount(item.getIntValue("count"));
                        defs.add(def);
                    }
                }
            }
        } catch (Exception e) {
            log.warn("读取FPGA通道配置失败，使用默认配置：{}", e.getMessage());
        }
        if (defs.isEmpty()) {
            defs = Arrays.asList(
                    channelDef("Global", 1),
                    channelDef("FwdRegion", 12),
                    channelDef("FwdNarrow", 32),
                    channelDef("RetRegion", 4),
                    channelDef("RetNarrow", 8)
            );
        }
        channelDefs = defs;
        channelDefsTime = now;
        return channelDefs;
    }

    private ChannelDef channelDef(String type, int count) {
        ChannelDef def = new ChannelDef();
        def.setType(type);
        def.setCount(count);
        return def;
    }

    /* ---------------- 地图目标定位 ---------------- */

    /**
     * 随机取一个控守波束，模拟目标落在地图上可见的波束范围内
     */
    private BeamPoint pickBeam() {
        List<BeamPoint> points = getBeamPoints();
        if (points.isEmpty()) return null;
        return points.get(random.nextInt(points.size()));
    }

    /**
     * 读取控守波束的多边形中心点，60秒缓存；前端只展示控守波束内的目标，故模拟目标需使用这些波束号
     */
    private List<BeamPoint> getBeamPoints() {
        long now = System.currentTimeMillis();
        if (beamPoints != null && now - beamPointsTime < 60 * 1000L) return beamPoints;
        List<BeamPoint> points = new ArrayList<>();
        try {
            SpotBeamConfVO conf = spotBeamConfService.getSpotBeamConf();
            if (conf != null && conf.getSatelliteId() != null) {
                List<Integer> controlBeams = new ArrayList<>();
                if (conf.getRegionalSpotBeamId() != null) controlBeams.addAll(conf.getRegionalSpotBeamId());
                if (conf.getNarrowSpotBeamId() != null) controlBeams.addAll(conf.getNarrowSpotBeamId());

                SpotBeamInfoDTO dto = new SpotBeamInfoDTO();
                dto.setSatelliteId(conf.getSatelliteId());
                dto.setSystemType(conf.getSystemType() != null ? conf.getSystemType() : "B");
                dto.setDay(30);
                List<SpotBeamInfo> infos = spotBeamInfoService.getSpotBeamInfoBySatelliteId(dto);
                if (infos != null) {
                    for (SpotBeamInfo info : infos) {
                        if (info.getSpotBeamId() == null) continue;
                        if (!controlBeams.isEmpty() && !controlBeams.contains(info.getSpotBeamId())) continue;
                        double[] center = centerOf(info.getPosition());
                        if (center == null) continue;
                        points.add(new BeamPoint(info.getSpotBeamId(), center[0], center[1]));
                    }
                }
            }
        } catch (Exception e) {
            log.warn("读取点波束位置失败，模拟目标使用默认坐标：{}", e.getMessage());
        }
        beamPoints = points;
        beamPointsTime = now;
        return beamPoints;
    }

    /**
     * 计算波束多边形中心点，position 为 [[纬度, 经度], ...] 的字符串
     */
    private double[] centerOf(String position) {
        if (position == null || position.isEmpty()) return null;
        try {
            JSONArray array = JSONArray.parseArray(position);
            if (array == null || array.isEmpty()) return null;
            double sumLon = 0;
            double sumLat = 0;
            int count = 0;
            for (int i = 0; i < array.size(); i++) {
                JSONArray item = array.getJSONArray(i);
                if (item == null || item.size() < 2) continue;
                double lat = item.getDoubleValue(0);
                double lon = item.getDoubleValue(1);
                if (lon > 180) lon -= 360;
                sumLat += lat;
                sumLon += lon;
                count++;
            }
            if (count == 0) return null;
            return new double[]{sumLon / count, sumLat / count};
        } catch (Exception e) {
            return null;
        }
    }

    /* ---------------- 行动控制（模式Ⅱ）页面数据 ---------------- */

    private void safeMockAttackTasks() {
        try {
            mockAttackTasks();
        } catch (Exception e) {
            log.error("模拟任务列表异常", e);
        }
    }

    /**
     * 任务列表：行动控制页面只查模式Ⅱ（working_mode=2）的任务，表里没有时插入模拟行动
     */
    private void mockAttackTasks() {
        Long count = taskMapper.selectCount(new QueryWrapper<Task>().eq("working_mode", 2).eq("delete_flag", 0));
        if (count != null && count > 0) return;
        Integer[] taskTypes = {6, 7, 15, 16};
        Integer[] statuses = {2, 5, 7, 9};
        Date now = new Date();
        for (int i = 0; i < 8; i++) {
            TargetProfile profile = targets.get(i % targets.size());
            Task task = new Task();
            task.setTaskId("SIM2026121500" + i);
            task.setRunnerId("SIM-RUNNER-01");
            task.setName("模拟行动-" + (i + 1));
            task.setOwner("admin");
            task.setAccount("admin");
            task.setCreateTime(new Date(now.getTime() - i * 60000L));
            task.setExecTime(new Date(now.getTime() - i * 60000L));
            task.setStartTime(new Date(now.getTime() - i * 60000L));
            task.setEndTime(new Date(now.getTime() + 3600000L));
            task.setStatus(statuses[i % statuses.length]);
            task.setResult(1);
            task.setDeleteFlag(0);
            task.setExecMode(1);
            task.setWorkingMode(2);
            task.setTrainingMode(0);
            task.setTaskTypeId(taskTypes[i % taskTypes.length]);
            task.setSid(1);
            task.setTxPower(50);
            task.setImsi(profile.getImsi());
            task.setImei(profile.getImei());
            task.setUeClass(profile.getUeClass());
            task.setSatelliteId(5);
            task.setSpotBeamId(241);
            task.setLUpFreq(1545000000 + i * 1000000);
            task.setLDownFreq(1626500000 + i * 1000000);
            task.setBearType(13);
            task.setDuration(60);
            task.setCipher(1);
            task.setUpdateTime(now);
            taskMapper.insert(task);
        }
        log.info("已生成8条模式Ⅱ模拟行动");
    }

    private void safeMockAdsorbUsers() {
        try {
            mockAdsorbUsers();
        } catch (Exception e) {
            log.error("模拟目标态势异常", e);
        }
    }

    /**
     * 目标态势：写入目标缓存并推送 0xBA
     */
    private void mockAdsorbUsers() {
        List<BeamPoint> beams = getBeamPoints();
        List<AdsorbUser> users = new ArrayList<>();
        for (int i = 0; i < targets.size(); i++) {
            TargetProfile profile = targets.get(i);
            BeamPoint beam = beams.isEmpty() ? null : beams.get(i % beams.size());
            double baseLon = beam != null ? beam.getLongitude() : profile.getLongitude();
            double baseLat = beam != null ? beam.getLatitude() : profile.getLatitude();
            AdsorbUser user = new AdsorbUser();
            user.setImsi(profile.getImsi());
            user.setImei(profile.getImei());
            user.setBUserName(profile.getUserName());
            user.setRunnerId("SIM-RUNNER-01");
            user.setStatus(i % 3);
            user.setReportStatus(1);
            user.setUeClass(profile.getUeClass());
            user.setImportantLevel(0);
            user.setSpotBeamId(beam != null ? beam.getSpotBeamId() : profile.getSpotBeamId());
            user.setLongitude(round6(baseLon + (random.nextDouble() - 0.5) * 0.04));
            user.setLatitude(round6(baseLat + (random.nextDouble() - 0.5) * 0.04));
            user.setTime(String.format("%02d:%02d:%02d", 0, 3 + i, 20 + random.nextInt(40)));
            user.setUpdateTime(new Date());
            user.setCreateTime(new Date());
            users.add(user);
        }
        redisCache.deleteObject(RedisConstants.REDIS_ADSORB_USER_DATA_LIST);
        redisCache.setCacheList(RedisConstants.REDIS_ADSORB_USER_DATA_LIST, users);
        sendStringMessageAll(sendJsonToString(KafkaConstants.ATTACK_TASK_2_USER_STATUS, users, null, null), false);
    }

    private void safeMockSystemSignals() {
        try {
            mockSystemSignals();
        } catch (Exception e) {
            log.error("模拟系统信令异常", e);
        }
    }

    /**
     * 系统信令：写入攻击信令缓存（页面通过 getList 读取）
     */
    private void mockSystemSignals() {
        LocalDateTime utcNow = LocalDateTime.now(ZoneOffset.UTC);
        List<TxSignalData> list = new ArrayList<>();
        for (int i = 0; i < 24; i++) {
            TargetProfile profile = targets.get(i % targets.size());
            TxSignalData data = new TxSignalData();
            data.setUserId(profile.getUserId());
            data.setTaskId("SIM2026121500" + (i % 8));
            data.setSatelliteId(profile.getSatelliteId());
            data.setSystemType("B");
            data.setModemNo(1);
            data.setSerialnum(1000 + i);
            data.setStartTime(utcNow.minusSeconds(i * 7L));
            data.setLDownFreq(profile.getLDownFreq());
            data.setLUpFreq(profile.getLUpFreq());
            data.setSignalType(SIGNAL_TYPES[i % SIGNAL_TYPES.length]);
            data.setSignalDirection(i % 2);
            data.setSignalBcnid(profile.getSignalBcnid());
            data.setSignalTbcnid(profile.getSignalTbcnid());
            data.setUserBcnid(profile.getUserBcnid());
            data.setUserTbcnid(profile.getUserTbcnid());
            data.setSpotBeamId(profile.getSpotBeamId());
            data.setUeClass(profile.getUeClass());
            data.setCipherFlag(i % 2);
            data.setImsi(profile.getImsi());
            data.setImei(profile.getImei());
            data.setImeisv(profile.getImei() + "01");
            data.setPtmsi(profile.getPtmsi());
            data.setTmsi(profile.getPtmsi());
            data.setCallerNumber(profile.getCallerNumber());
            data.setCalledNumber(profile.getCalledNumber());
            data.setPdpAddress(profile.getPdpAddress());
            data.setLongitude(profile.getLongitude());
            data.setLatitude(profile.getLatitude());
            data.setCallDirection(0);
            data.setRegisterCause(0);
            list.add(data);
        }
        redisCache.deleteObject(RedisConstants.REDIS_SYSTEM_SIGNAL_LIST);
        redisCache.setCacheList(RedisConstants.REDIS_SYSTEM_SIGNAL_LIST, list);
    }

    private void safeMockAttackMode() {
        try {
            mockAttackMode();
        } catch (Exception e) {
            log.error("模拟行动模式状态异常", e);
        }
    }

    /**
     * 行动态势：推送行动状态（0xB1，需 status=2 前端才展示通道）和接收/攻击通道状态（0xB3）
     */
    private void mockAttackMode() throws Exception {
        JSONArray allChannels = buildChannelList();
        JSONArray channelList = new JSONArray();
        for (int i = 0; i < Math.min(8, allChannels.size()); i++) {
            channelList.add(allChannels.getJSONObject(i));
        }
        JSONArray attackList = new JSONArray();
        for (int i = 0; i < 4; i++) {
            JSONObject item = new JSONObject(true);
            item.put("channalNo", 200 + i);
            item.put("bearType", 13);
            item.put("frequency", 1525000000 + i * 2000000);
            item.put("fecNum", 100000 + random.nextInt(900000));
            item.put("status", i % 2);
            attackList.add(item);
        }
        JSONObject sendMap = new JSONObject(true);
        sendMap.put("channelList", channelList);
        sendMap.put("attackList", attackList);
        sendStringMessageAll(sendJsonToString(KafkaConstants.ATTACK_SITUATION, jsonMapper.writeValueAsString(sendMap), null, null), false);
    }

    /* ---------------- 综合阅览（信号/报文/目标）页面数据 ---------------- */

    private void safeMockNewspaperData() {
        try {
            mockNewspaperSignals();
        } catch (Exception e) {
            log.error("模拟信号阅览数据异常", e);
        }
        try {
            mockNewspaperMessages();
        } catch (Exception e) {
            log.error("模拟报文阅览数据异常", e);
        }
        try {
            mockNewspaperUsers();
        } catch (Exception e) {
            log.error("模拟目标阅览数据异常", e);
        }
    }

    /**
     * 信号阅览：卫星信号表当天没有数据时补 60 条
     */
    private void mockNewspaperSignals() {
        LocalDateTime todayStart = LocalDate.now(ZoneOffset.UTC).atStartOfDay();
        Long count = signalDataMapper.selectCount(new QueryWrapper<SignalData>().ge("start_time", todayStart));
        if (count != null && count > 0) return;
        LocalDateTime base = LocalDateTime.now(ZoneOffset.UTC).minusMinutes(90);
        for (int i = 0; i < 60; i++) {
            SignalData data = buildSignal(targets.get(i % targets.size()));
            data.setStartTime(base.plusMinutes(i));
            // 信令表 tBcnid 字段只有3位，入库时使用纯数字编号
            data.setSignalTbcnid(String.format("%03d", 101 + i % 8));
            data.setUserTbcnid(String.format("%03d", 101 + i % 8));
            signalDataMapper.insert(data);
        }
        log.info("已生成60条信号阅览模拟数据");
    }

    /**
     * 报文阅览：报文视图由 audio/g3_fax/ip/sms/speech 等表 union 而成，向 audio 表补 30 条话音报文
     */
    private void mockNewspaperMessages() {
        Long count = audioMapper.selectCount(new QueryWrapper<Audio>()
                .ge("create_time", LocalDate.now(ZoneOffset.UTC).atStartOfDay()));
        if (count != null && count > 0) return;
        LocalDateTime base = LocalDateTime.now(ZoneOffset.UTC).minusMinutes(120);
        for (int i = 0; i < 30; i++) {
            TargetProfile profile = targets.get(i % targets.size());
            Audio audio = new Audio();
            audio.setFileNo("FILE" + (900000 + i));
            audio.setSystemType("B");
            audio.setSatelliteId(18);
            audio.setModeNo("1");
            audio.setLDownFreq("1626500000");
            audio.setLUpFreq("1545000000");
            audio.setSignalBcnid("B101");
            audio.setSignalTbcnid(String.format("%03d", 101 + i % 8));
            audio.setUserBcnid("UB101");
            audio.setUserTbcnid(String.format("%03d", 101 + i % 8));
            audio.setSpotBeamId(241);
            audio.setServiceType(1);
            audio.setServiceCode(SERVICE_CODES[i % SERVICE_CODES.length]);
            audio.setCallDirection(i % 2);
            audio.setUeClassId(profile.getUeClass());
            audio.setCipheringFlag(1);
            audio.setImsi(profile.getImsi());
            audio.setTmsi(String.format("%08X", 0x6000 + i));
            audio.setImei(profile.getImei());
            audio.setImeisv(profile.getImei() + "1");
            audio.setPtmsi(String.format("%08X", 0x6000 + i));
            audio.setCallerNumber("008613900002" + String.format("%02d", i));
            audio.setCalledNumber("008613900012" + String.format("%02d", i));
            audio.setPdpAddress("10.30.1." + (20 + i % 20));
            audio.setLongitude(round6(121.40 + i * 0.01));
            audio.setLatitude(round6(31.20 + i * 0.005));
            audio.setImportanceLevel(2);
            LocalDateTime start = base.plusMinutes(i * 3L);
            audio.setStartTime(start);
            audio.setEndTime(start.plusSeconds(45));
            audio.setFileType(1);
            audio.setCreateTime(new Date());
            audio.setVoiceDuration(30 + i);
            audioMapper.insert(audio);
        }
        log.info("已生成30条报文阅览模拟数据");
    }

    /**
     * 目标阅览：补 8 个模拟目标及其 IMSI/IMEI 信息
     */
    private void mockNewspaperUsers() {
        Long count = bUserInfoMapper.selectCount(new QueryWrapper<BUserInfo>().likeRight("name", "模拟目标"));
        if (count != null && count > 0) return;
        String[] countries = {"中国", "中国", "俄罗斯", "印度", "越南", "菲律宾", "马来西亚", "印度尼西亚"};
        for (int i = 0; i < 8; i++) {
            TargetProfile profile = targets.get(i % targets.size());
            BUserInfo user = new BUserInfo();
            user.setName("模拟目标-" + (i + 1));
            user.setDescription("模拟重点用户，" + countries[i]);
            user.setCountry(countries[i]);
            user.setCreateUserName("admin");
            user.setCreateUserId(1);
            user.setCreateTime(new Date());
            user.setUpdateTime(new Date());
            user.setImportantLevel(i % 3 + 1);
            bUserInfoMapper.insert(user);

            SimCardInfo sim = new SimCardInfo();
            sim.setImsi(profile.getImsi());
            sim.setBUserId(user.getId().intValue());
            sim.setSatelliteId(5);
            sim.setSpotBeamId(241);
            sim.setUpdateTime(new Date());
            simCardInfoMapper.insert(sim);

            BDeviceInfo device = new BDeviceInfo();
            device.setImei(profile.getImei());
            device.setImeisv(profile.getImei() + "1");
            device.setUeClass(profile.getUeClass());
            device.setCipherFlag("1");
            device.setBUserId(user.getId().intValue());
            device.setSatelliteId(5);
            device.setSpotBeamId(241);
            device.setUpdateTime(new Date());
            bDeviceInfoMapper.insert(device);
        }
        log.info("已生成8个目标阅览模拟数据");
    }

    /* ---------------- 行动模块（系统信号生成模式）启停 ---------------- */

    private void safeMockRunner() {
        try {
            mockRunner();
        } catch (Exception e) {
            log.error("模拟行动模块状态异常", e);
        }
    }

    /**
     * 模拟行动模块心跳与启停：
     * 1. 维持行动模块心跳，前端点击启动/停止不再提示“行动模块已超时”
     * 2. 启动中 -> 运行中、停止中 -> 停止，状态落库，刷新页面后仍保持
     * 3. 运行中每3秒推送一次状态和行动时长
     */
    private void mockRunner() {
        KafkaRunnerStatus kafkaStatus = new KafkaRunnerStatus();
        kafkaStatus.setAttackRunnerId("SIM-RUNNER-01");
        kafkaStatus.setStatus(RunnerConstants.ATTACK_START);
        kafkaStatus.setAttackRunnerType(RunnerConstants.WORKING_MODE_2);
        redisCache.setCacheObject(RedisConstants.REDIS_KAFKA_ATTACK_STATUS, kafkaStatus);

        Date now = new Date();
        AttackRunner runner = attackRunnerMapper.selectOne(new QueryWrapper<AttackRunner>()
                .orderByDesc("create_time").last("limit 1"));
        if (runner == null) {
            runner = new AttackRunner();
            runner.setRunnerId("SIM-RUNNER-01");
            runner.setWorkingMode(RunnerConstants.WORKING_MODE_2);
            runner.setSatelliteId(5);
            runner.setStatus(RunnerConstants.ATTACK_STATUS_RUNNING);
            runner.setStartTime(now);
            runner.setCreateTime(now);
            runner.setUpdateTime(now);
            attackRunnerMapper.insert(runner);
        } else if (RunnerConstants.ATTACK_STATUS_STARTING.equals(runner.getStatus())) {
            runner.setStatus(RunnerConstants.ATTACK_STATUS_RUNNING);
            if (runner.getStartTime() == null) runner.setStartTime(now);
            runner.setUpdateTime(now);
            attackRunnerMapper.updateById(runner);
        } else if (RunnerConstants.ATTACK_STATUS_STOPPING.equals(runner.getStatus())
                || RunnerConstants.ATTACK_STATUS_STOP.equals(runner.getStatus())
                || runner.getStatus() == null) {
            // 停止中、历史停止记录统一落到“待启动”，刷新后按钮可再次启动
            runner.setStatus(RunnerConstants.ATTACK_STATUS_PENDING);
            runner.setEndTime(now);
            runner.setUpdateTime(now);
            attackRunnerMapper.updateById(runner);
        }

        JSONObject data = new JSONObject(true);
        data.put("runnerId", runner.getRunnerId());
        boolean running = RunnerConstants.ATTACK_STATUS_RUNNING.equals(runner.getStatus());
        data.put("status", running ? RunnerConstants.ATTACK_STATUS_RUNNING : RunnerConstants.ATTACK_STATUS_PENDING);
        if (running) {
            long start = runner.getStartTime() != null ? runner.getStartTime().getTime() : System.currentTimeMillis();
            data.put("runningTime", Math.max(0, System.currentTimeMillis() - start));
        }
        sendStringMessageAll(sendJsonToString(KafkaConstants.ATTACK_RUNNER, data, null, null), false);
    }

    /* ---------------- 行动控制（模式Ⅰ）页面数据 ---------------- */

    private void safeMockMode1() {
        try {
            mockMode1();
        } catch (Exception e) {
            log.error("模拟模式Ⅰ数据异常", e);
        }
    }

    /**
     * 模式Ⅰ：4 个攻击通道卡片（0x211）+ 行动过程信令（0x201），通道内的行动同时写入任务表
     */
    private void mockMode1() {
        if (mode1Channels.isEmpty()) {
            buildMode1Channels();
            // 通道数据只推送一次，后续靠前端增量刷新，避免整段重刷
            if (!mode1Channels.isEmpty()) {
                sendStringMessageAll(sendJsonToString(CHANNEL_STATUS, mode1Channels, null, null), false);
            }
        }
        if (mode1Channels.isEmpty()) return;

        // 行动过程是持续滚动的信令流：每个通道每次推送一条，前端逐条追加
        LocalDateTime utcNow = LocalDateTime.now(ZoneOffset.UTC);
        for (int i = 0; i < mode1Channels.size(); i++) {
            JSONObject channel = mode1Channels.getJSONObject(i);
            JSONObject details = channel.getJSONObject("taskDetails");
            TxSignalData signal = buildMockSignal(details.getString("taskId"), details.getString("imsi"),
                    mode1SignalCursor++, utcNow);
            // 实时推送的信令带上唯一ID，便于前端按ID去重/滚动
            signal.setId(processSignalId.incrementAndGet());
            sendStringMessageAll(sendJsonToString(TX_SIGNAL_DATA, signal, null, null), false);
        }
    }

    private void buildMode1Channels() {
        Integer[] taskTypes = {1, 2, 1, 2};
        Integer[] statuses = {5, 2, 5, 2};
        for (int i = 0; i < 4; i++) {
            TargetProfile profile = targets.get(i);
            String taskId = "SIM120261215" + i;
            String tbcnid = String.format("%03d", 201 + i);
            Long exists = taskMapper.selectCount(new QueryWrapper<Task>().eq("task_id", taskId));
            if (exists == null || exists == 0) {
                Date now = new Date();
                Task task = new Task();
                task.setTaskId(taskId);
                task.setRunnerId("SIM-MODE1-RUNNER");
                task.setName("模拟模式Ⅰ行动-" + (i + 1));
                task.setOwner("admin");
                task.setAccount("admin");
                task.setCreateTime(new Date(now.getTime() - i * 120000L));
                task.setExecTime(new Date(now.getTime() - i * 120000L));
                task.setStartTime(new Date(now.getTime() - i * 120000L));
                task.setEndTime(new Date(now.getTime() + 3600000L));
                task.setStatus(statuses[i]);
                task.setResult(0);
                task.setDeleteFlag(0);
                task.setExecMode(1);
                task.setWorkingMode(1);
                task.setTrainingMode(0);
                task.setTaskTypeId(taskTypes[i]);
                task.setSid(1);
                task.setTxPower(50);
                task.setImsi(profile.getImsi());
                task.setImei(profile.getImei());
                task.setUeClass(profile.getUeClass());
                task.setSatelliteId(5);
                task.setSpotBeamId(241);
                task.setTbcnid(tbcnid);
                task.setLUpFreq(1545000000 + i * 1000000);
                task.setLDownFreq(1626500000 + i * 1000000);
                task.setBearType(13);
                task.setDuration(60);
                task.setCipher(1);
                task.setUpdateTime(now);
                taskMapper.insert(task);
            }

            // 行动过程历史信令：打开页面即可看到一条较长的过程记录
            Long historyCount = txSignalDataMapper.selectCount(new QueryWrapper<TxSignalData>().eq("task_id", taskId));
            if (historyCount == null || historyCount == 0) {
                LocalDateTime base = LocalDateTime.now(ZoneOffset.UTC).minusSeconds(90);
                for (int k = 0; k < 45; k++) {
                    TxSignalData history = buildMockSignal(taskId, profile.getImsi(), k, base.plusSeconds(k * 2L));
                    txSignalDataMapper.insert(history);
                }
            }

            // 攻击通道表绑定任务，页面初始化时接口即可返回通道详情，不再依赖整段推送
            bindAttackChannel(i, taskId);

            JSONObject details = new JSONObject(true);
            details.put("taskId", taskId);
            details.put("name", "模拟模式Ⅰ行动-" + (i + 1));
            details.put("imsi", profile.getImsi());
            details.put("imei", profile.getImei());
            details.put("ueClass", profile.getUeClass());
            details.put("spotBeamId", 241);
            details.put("tbcnid", tbcnid);
            details.put("taskTypeId", taskTypes[i]);
            details.put("status", statuses[i]);

            JSONObject channel = new JSONObject(true);
            channel.put("channelNo", i);
            channel.put("taskId", taskId);
            channel.put("taskDetails", details);
            mode1Channels.add(channel);
        }
        log.info("已生成模式Ⅰ的4个模拟攻击通道");
    }

    /**
     * 模式Ⅰ任务绑定到攻击通道表，页面初始化时 getVoList 就能返回带任务详情的通道
     */
    private void bindAttackChannel(int channelNo, String taskId) {
        List<AttackChannel> channels = attackChannelMapper.selectList(new QueryWrapper<AttackChannel>().eq("channel_no", channelNo));
        if (channels == null || channels.isEmpty()) {
            AttackChannel channel = new AttackChannel();
            channel.setChannelNo(channelNo);
            channel.setTaskId(taskId);
            channel.setUpdateTime(new Date());
            attackChannelMapper.insert(channel);
            return;
        }
        AttackChannel channel = channels.get(0);
        if (!taskId.equals(channel.getTaskId())) {
            channel.setTaskId(taskId);
            channel.setUpdateTime(new Date());
            attackChannelMapper.updateById(channel);
        }
    }

    private TxSignalData buildMockSignal(String taskId, String imsi, int seq, LocalDateTime startTime) {
        TxSignalData data = new TxSignalData();
        data.setTaskId(taskId);
        data.setImsi(imsi);
        data.setUserId("SIM1-" + imsi.substring(imsi.length() - 3));
        data.setSatelliteId(5);
        data.setSystemType("B");
        data.setModemNo(1);
        data.setSerialnum(2000 + seq);
        data.setStartTime(startTime);
        data.setLDownFreq("1626500000");
        data.setLUpFreq("1545000000");
        data.setSignalType(SIGNAL_TYPES[seq % SIGNAL_TYPES.length]);
        data.setSignalName(SIGNAL_NAMES[seq % SIGNAL_NAMES.length]);
        data.setSignalDirection(seq % 2);
        data.setSignalBcnid("B201");
        data.setSignalTbcnid("201");
        data.setUserBcnid("UB201");
        data.setUserTbcnid("201");
        data.setSpotBeamId(241);
        data.setUeClass(12);
        data.setCipherFlag(1);
        String ptmsi = String.format("%08X", 0x5000 + seq % 100);
        data.setPtmsi(ptmsi);
        data.setTmsi(ptmsi);
        data.setImei("865000000000001");
        data.setImeisv("8650000000000011");
        data.setCallerNumber("00861380000001");
        data.setCalledNumber("00861380000002");
        data.setPdpAddress("10.30.1.11");
        data.setLongitude(121.4737);
        data.setLatitude(31.2304);
        return data;
    }

    /* ---------------- 目标池与工具方法 ---------------- */

    private List<TargetProfile> buildTargets() {
        List<TargetProfile> list = new ArrayList<>();
        String[] names = {"目标终端-01", "目标终端-02", "目标终端-03", "目标终端-04",
                "目标终端-05", "目标终端-06", "目标终端-07", "目标终端-08"};
        int[] beams = {1, 2, 3, 4, 5, 6, 7, 8};
        for (int i = 0; i < names.length; i++) {
            TargetProfile profile = new TargetProfile();
            profile.setUserName(names[i]);
            profile.setUserId("U" + (10001 + i));
            profile.setImsi("2341500000000" + (i + 1));
            profile.setImei("86500000000000" + (i + 1));
            profile.setPtmsi(String.format("%08X", 0x1200 + i));
            profile.setSignalBcnid("B10" + (i + 1));
            profile.setSignalTbcnid("S10" + (i + 1));
            profile.setUserBcnid("UB10" + (i + 1));
            profile.setUserTbcnid("US10" + (i + 1));
            profile.setCallerNumber("00861390000" + (10 + i));
            profile.setCalledNumber("00861390001" + (10 + i));
            profile.setPdpAddress("10.10." + (i + 1) + ".11");
            profile.setSpotBeamId(beams[i]);
            profile.setSatelliteId(18 + (i % 3));
            profile.setUeClass(UE_CLASSES[i % UE_CLASSES.length]);
            profile.setLUpFreq(String.valueOf(1545000000 + i * 1000000L));
            profile.setLDownFreq(String.valueOf(1626500000 + i * 1000000L));
            profile.setLongitude(121.4737 + i * 0.15);
            profile.setLatitude(31.2304 + i * 0.12);
            list.add(profile);
        }
        return list;
    }

    private double round2(double value) {
        return Math.round(value * 100D) / 100D;
    }

    private double round6(double value) {
        return Math.round(value * 1000000D) / 1000000D;
    }

    private double round8(double value) {
        return Math.round(value * 100000000D) / 100000000D;
    }

    /**
     * 模拟目标信息
     */
    @Data
    private static class TargetProfile {
        private String userId;
        private String userName;
        private String imsi;
        private String imei;
        private String ptmsi;
        private String signalBcnid;
        private String signalTbcnid;
        private String userBcnid;
        private String userTbcnid;
        private String callerNumber;
        private String calledNumber;
        private String pdpAddress;
        private Integer spotBeamId;
        private Integer satelliteId;
        private Integer ueClass;
        private String lUpFreq;
        private String lDownFreq;
        private double longitude;
        private double latitude;
    }

    /**
     * FPGA 通道配置项
     */
    @Data
    private static class ChannelDef {
        private String type;
        private int count;
    }

    /**
     * 波束中心点
     */
    @Data
    private static class BeamPoint {
        private Integer spotBeamId;
        private double longitude;
        private double latitude;

        BeamPoint(Integer spotBeamId, double longitude, double latitude) {
            this.spotBeamId = spotBeamId;
            this.longitude = longitude;
            this.latitude = latitude;
        }
    }
}
