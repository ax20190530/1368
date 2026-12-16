package com.hssystem.common.kafka;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.hssystem.common.constant.KafkaConstants;
import com.hssystem.common.constant.RedisConstants;
import com.hssystem.common.constant.WebSocketConstant;
import com.hssystem.common.enums.AppModular;
import com.hssystem.common.enums.PayloadType;
import com.hssystem.common.kafka.model.*;
import com.hssystem.common.kafka.service.ProducerService;
import com.hssystem.common.redis.RedisCache;
import com.hssystem.common.ws.WsServerEndpoint;
import com.hssystem.dto.bgan.SpotBeamInfoDTO;
import com.hssystem.dto.bganAttack.SaveOrEditTaskDTO;
import com.hssystem.model.bgan.*;
import com.hssystem.model.bganAttack.Task;
import com.hssystem.model.system.FleetAntennaStatus;
import com.hssystem.model.system.SignalChainStatus;
import com.hssystem.scheduled.UpdateLocalDate;
import com.hssystem.service.bgan.*;
import com.hssystem.service.bganAttack.*;
import com.hssystem.service.sysUser.SafetyParamConfigService;
import com.hssystem.service.system.DevOpsService;
import com.hssystem.service.system.SystemMonitorService;
import com.hssystem.service.system.impl.DevOpsServiceImpl;
import com.hssystem.utils.FastJsonUtil;
import com.hssystem.utils.StringUtils;
import com.hssystem.vo.bgan.BeanInfoVO;
import com.hssystem.vo.bgan.NarrowFreqInfoVO;
import com.hssystem.vo.bgan.SatelliteVO;
import com.hssystem.vo.bgan.SpotBeamConfVO;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.time.FastDateFormat;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.TimeUnit;

import static com.hssystem.common.constant.KafkaConstants.*;
import static com.hssystem.common.constant.KafkaConstants.ADDA_INFO;
import static com.hssystem.common.constant.LoggerConstants.SYS_USER;
import static com.hssystem.common.constant.RedisConstants.*;
import static com.hssystem.common.constant.XmlConstants.TEXT;
import static com.hssystem.common.ws.WsServerEndpoint.sendJsonToString;
import static com.hssystem.common.ws.WsServerEndpoint.sendStringMessageAll;

@Slf4j
@Component
public class KafkaConsumer {

    Logger logger = LoggerFactory.getLogger(SYS_USER);

    @Resource
    RedisCache redisCache;
    @Resource
    private SignalDataService signalDataService;
    @Resource
    private SatelliteService satelliteService;
    @Resource
    private SpotBeamMapService spotBeamMapService;
    @Resource
    private SpotBeamInfoService spotBeamInfoService;
    @Resource
    private RegionalLbandFreqService regionalLbandFreqService;
    @Resource
    private RegionalRegisterFreqService regionalRegisterFreqService;
    @Resource
    private UnknowService unknowService;
    @Resource
    private SpeechService speechService;
    @Resource
    private AudioService audioService;
    @Resource
    private UdiIsdnService udiIsdnService;
    @Resource
    private RdiIsdnService rdiIsdnService;
    @Resource
    private IpService ipService;
    @Resource
    private VbdService vbdService;
    @Resource
    private SmsService smsService;
    @Resource
    private G3FaxService g3FaxService;
    @Resource
    private SpotBeamConfService spotBeamConfService;
    @Resource
    private StrictControlService strictControlService;
    @Resource
    private TargetPositionService targetPositionService;
    @Resource
    private AttackRunnerService attackRunnerService;
    @Resource
    private AttackSignalDataService attackSignalDataService;
    @Resource
    private TaskService taskService;
    @Resource
    private SystemMonitorService systemMonitorService;
    @Resource
    private DevOpsService devOpsService;
    @Resource
    private TxSignalDataService txSignalDataService;
    @Resource
    private DeviceLocationService deviceLocationService;
    @Resource
    private TaskProcessEvalService taskProcessEvalService;
    @Resource
    private AdsorbUserService adsorbUserService;
    @Resource
    private ProducerService producerService;

    @Resource
    private AttackChannelService attackChannelService;
    @Resource
    private SafetyParamConfigService safetyParamConfigService;

    //监听消费
    @KafkaListener(topics = TOPIC_MAINTENANCE, groupId = COMMON_GROUP)
    public void onMaintenanceMessage(ConsumerRecord<String, Object> record) {
        try {
            if (record == null) return;
            if (FPGA_CHANNEL_STATUS_KEY.equals(record.key())) {
                RecordData recordData = getRecordXml(record.value().toString());
                if (recordData == null) return;
                Integer payloadType = recordData.getPayloadType();
                if (payloadType == null) return;
                String data = recordData.getStrData();
                JSONObject jo = FastJsonUtil.stringToFastJson(data);
                if (jo == null) return;
                if (SPOT_BEAM_CONF.equals(payloadType)) {
                    spotBeamConfService.handleSpotBeamConf(jo);
                    sendStringMessageAll(sendJsonToString(payloadType, null, null, null), false);
                    return;
                }
                if (B_FPGA_CONFIG.equals(payloadType)) {
                    log.info("接收到下发的通道配置确认通知！");
                    DevOpsServiceImpl.issueFpgaChannelConfig = true;
                    return;
                }
                if (B_SIGNAL_ATTENUATION_RESP.equals(payloadType)) {
                    devOpsService.handleStationConfig(jo, payloadType);
                }
            }
        } catch (Exception e) {
            log.error("Maintenance Exception", e);
        }
    }

    //监听消费
    @KafkaListener(topics = TOPIC_MAINTENANCE, groupId = CHANNEL_GROUP)
    public void channelMaintenance(ConsumerRecord<String, Object> record) {
        try {
            if (record == null) return;
            if (FPGA_CHANNEL_STATUS_KEY.equals(record.key())) {
                RecordData recordData = getRecordXml(record.value().toString());
                if (recordData == null) return;
                Integer payloadType = recordData.getPayloadType();
                if (payloadType == null) return;
                String data = recordData.getStrData();
                JSONObject jo = FastJsonUtil.stringToFastJson(data);
                if (jo == null) return;
                if (CONTROL_LIST.equals(payloadType)) {
                    JSONArray jsonArray = JSONArray.parseArray(jo.getString(FPGA_CHANNEL_STATUS_KEY));
                    log.info("接收到通道控守数据：{}", jsonArray);
                    String utcDate = jo.getString(UTC_DATE);
                    Map<String, Object> map = new HashMap<>();
                    map.put("channelList", jsonArray);
                    map.put("utcDate", utcDate);
                    ObjectMapper mapper = new ObjectMapper();
                    String sendData = mapper.writeValueAsString(map);
                    if (Objects.nonNull(jsonArray)) {
                        redisCache.setCacheObject(RedisConstants.COMMAND_CHANNEL_INFO, jsonArray.toJSONString(), 30, TimeUnit.SECONDS);
                    }
                    WsServerEndpoint.sendStringMessageByTopic(WebSocketConstant.CHANNEL_INFO_LIST,sendJsonToString(payloadType, sendData, null, null));

                    log.info("推送通道数据完成：{}",jsonArray);
                    // 添加通道数据缓存 过期30秒
                    Date gscDate = FastDateFormat.getInstance("yyyy-MM-dd HH:mm:ss").parse(utcDate);
                    Date lastDate = FastDateFormat.getInstance("yyyy-MM-dd HH:mm:ss").parse("2010-01-01 00:00:00");
                    if (gscDate.after(lastDate)) {
                        UpdateLocalDate.addReportTimeMap(1, new UpdateLocalDate.ReportDateVO(gscDate, 2, System.currentTimeMillis()));
                    }
                }
            }
        } catch (Exception e) {
            log.error("Maintenance Exception", e);
        }
    }

    //监听消费
    @KafkaListener(topics = TOPIC_BGANSIGNAL, groupId = COMMON_GROUP)
    public void onBGANSignalMessage(ConsumerRecord<String, Object> record) {
        try {
            if (record == null) {
                return;
            } else if (BROADCAST_KEY.equals(record.key())) {
                RecordData recordData = getRecordXml(record.value().toString());
                if (recordData == null) return;
                Integer payloadType = recordData.getPayloadType();
                if (SATELLITE_LIST.equals(payloadType)) {
                    //卫星位置
                    List<SatelliteVO> satellites = satelliteService.handleStrXml(recordData.getStrData());
                    ObjectMapper mapper = new ObjectMapper();
                    String sendData = mapper.writeValueAsString(satellites);
                    sendStringMessageAll(sendJsonToString(recordData.getPayloadType(), sendData, null, null), false);
                    return;
                } else if (REGIONAL_L_BAND_FREQ.equals(payloadType)) {
                    //前向频率
                    regionalLbandFreqService.handleStrXml(recordData.getStrData());
                    sendStringMessageAll(sendJsonToString(recordData.getPayloadType(), null, null, null), false);
                    return;
                } else if (WIDE_DOTS.equals(payloadType)) {
                    //区域波束
                    spotBeamMapService.handleStrXml(recordData.getStrData());
                    SpotBeamConfVO vo = spotBeamConfService.getSpotBeamConf();
                    SpotBeamInfoDTO dto = new SpotBeamInfoDTO();
                    dto.setSystemType(vo.getSystemType());
                    dto.setSatelliteId(vo.getSatelliteId());
                    dto.setDay(30);
                    List<SpotBeamInfo> spotBeamInfos = spotBeamInfoService.getSpotBeamInfoBySatelliteId(dto);
                    ObjectMapper mapper = new ObjectMapper();
                    String sendData = mapper.writeValueAsString(spotBeamInfos);
                    sendStringMessageAll(sendJsonToString(recordData.getPayloadType(), sendData, null, null), false);
                    spotBeamConfService.handleSpotBeamControl();
                    return;
                } else if (NARROW_DOTS.equals(payloadType)) {
                    //窄点波束
                    spotBeamMapService.handleStrXml(recordData.getStrData());
                    sendStringMessageAll(sendJsonToString(recordData.getPayloadType(), null, null, null), false);
                    return;
                } else if (REGIONAL_REGISTER_FREQ.equals(payloadType)) {
                    //反向频率
                    regionalRegisterFreqService.handleStrXml(recordData.getStrData());
                    sendStringMessageAll(sendJsonToString(recordData.getPayloadType(), null, null, null), false);
                    return;
                }
            } else if (POSITION_KEY.equals(record.key())) {
                RecordData recordData = getRecordXml(record.value().toString());
                if (recordData == null) return;
                Integer payloadType = recordData.getPayloadType();
                //目标位置
                if (TARGET_POSITION.equals(payloadType)) {
                    TargetPosition targetPosition = targetPositionService.handleStrXml(recordData.getStrData());
                    ObjectMapper mapper = new ObjectMapper();
                    String sendData = mapper.writeValueAsString(targetPosition);
                    sendStringMessageAll(sendJsonToString(recordData.getPayloadType(), sendData, null, null), false);
                    return;
                }
            } else if (USER_DATA_KEY.equals(record.key())) {
                RecordData recordData = getRecordXml(record.value().toString());
                if (recordData == null) return;
                Integer payloadType = recordData.getPayloadType();
                JSONObject xmlJson = FastJsonUtil.xmlToFastJson(recordData.getStrData());
                if (xmlJson == null) return;
                JSONObject UserDataSet = xmlJson.getJSONObject(USER_DATA_SET);
                if (UserDataSet == null) return;
                Integer serviceCode = UserDataSet.getJSONObject(SERVICE_CODE).getInteger(TEXT);
                if (serviceCode == null) return;
                if (VOICE_SERVICE.equals(payloadType)) {
                    //话音业务
                    if (UNKNOWN_CODE.equals(serviceCode)) {
                        Unknow unknow = unknowService.insertUnknow(UserDataSet, serviceCode);
                        redisCache.setCacheObject(REDIS_MESSAGE_DATA_LIST.concat(REDIS_COLON).concat(unknow.getFileNo()), unknow, REDIS_MESSAGE_DATA_LIST_DURATION, TimeUnit.MINUTES);
                    } else if (SPEECH_CODE.equals(serviceCode)) {
                        Speech speech = speechService.insertSpeech(UserDataSet, serviceCode);
                        redisCache.setCacheObject(REDIS_MESSAGE_DATA_LIST.concat(REDIS_COLON).concat(speech.getFileNo()), speech, REDIS_MESSAGE_DATA_LIST_DURATION, TimeUnit.MINUTES);
                    } else if (AUDIO_CODE.equals(serviceCode)) {
                        Audio audio = audioService.handleAudio(UserDataSet, serviceCode);
                        redisCache.setCacheObject(REDIS_MESSAGE_DATA_LIST.concat(REDIS_COLON).concat(audio.getFileNo()), audio, REDIS_MESSAGE_DATA_LIST_DURATION, TimeUnit.MINUTES);
                    } else if (UDI_ISDN_CODE.equals(serviceCode)) {
                        UdiIsdn udiIsdn = udiIsdnService.insertUdiIsdn(UserDataSet, serviceCode);
                        redisCache.setCacheObject(REDIS_MESSAGE_DATA_LIST.concat(REDIS_COLON).concat(udiIsdn.getFileNo()), udiIsdn, REDIS_MESSAGE_DATA_LIST_DURATION, TimeUnit.MINUTES);
                    } else if (RDI_ISDN_CODE.equals(serviceCode)) {
                        RdiIsdn rdiIsdn = rdiIsdnService.handleRdiIsdn(UserDataSet, serviceCode);
                        redisCache.setCacheObject(REDIS_MESSAGE_DATA_LIST.concat(REDIS_COLON).concat(rdiIsdn.getFileNo()), rdiIsdn, REDIS_MESSAGE_DATA_LIST_DURATION, TimeUnit.MINUTES);
                    } else if (G3_FAX_CODE.equals(serviceCode)) {
                        G3Fax g3Fax = g3FaxService.handleG3Fax(UserDataSet, serviceCode);
                        redisCache.setCacheObject(REDIS_MESSAGE_DATA_LIST.concat(REDIS_COLON).concat(g3Fax.getFileNo()), g3Fax, REDIS_MESSAGE_DATA_LIST_DURATION, TimeUnit.MINUTES);
                    }
                }
                if (MESSAGE_SERVICE.equals(payloadType)) {
                    //短消息业务
                    if (UNKNOWN_CODE.equals(serviceCode)) {
                        Unknow unknow = unknowService.insertUnknow(UserDataSet, serviceCode);
                        redisCache.setCacheObject(REDIS_MESSAGE_DATA_LIST.concat(REDIS_COLON).concat(unknow.getFileNo()), unknow, REDIS_MESSAGE_DATA_LIST_DURATION, TimeUnit.MINUTES);
                    }
                    if (VBD_CODE.equals(serviceCode)) {
                        Vbd vbd = vbdService.insertVbd(UserDataSet, serviceCode);
                        redisCache.setCacheObject(REDIS_MESSAGE_DATA_LIST.concat(REDIS_COLON).concat(vbd.getFileNo()), vbd, REDIS_MESSAGE_DATA_LIST_DURATION, TimeUnit.MINUTES);
                    }
                    if (SMS_CODE.equals(serviceCode)) {
                        Sms sms = smsService.insertSms(UserDataSet, serviceCode);
                        redisCache.setCacheObject(REDIS_MESSAGE_DATA_LIST.concat(REDIS_COLON).concat(sms.getFileNo()), sms, REDIS_MESSAGE_DATA_LIST_DURATION, TimeUnit.MINUTES);
                    }
                }
                if (GROUPING_SERVICE.equals(payloadType)) {
                    //分组业务
                    if (UNKNOWN_CODE.equals(serviceCode)) {
                        Unknow unknow = unknowService.insertUnknow(UserDataSet, serviceCode);
                        redisCache.setCacheObject(REDIS_MESSAGE_DATA_LIST.concat(REDIS_COLON).concat(unknow.getFileNo()), unknow, REDIS_MESSAGE_DATA_LIST_DURATION, TimeUnit.MINUTES);
                    }
                    if (IP_CODE.equals(serviceCode)) {
                        Ip ip = ipService.handleIp(UserDataSet, serviceCode);
                        redisCache.setCacheObject(REDIS_MESSAGE_DATA_LIST.concat(REDIS_COLON).concat(ip.getFileNo()), ip, REDIS_MESSAGE_DATA_LIST_DURATION, TimeUnit.MINUTES);
                    }
                }
                ObjectMapper mapper = new ObjectMapper();
                mapper.registerModule(new JavaTimeModule());
                mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
                List<Object> dataList = redisCache.getMultiCacheObject(REDIS_MESSAGE_DATA_LIST);
                String sendData = mapper.writeValueAsString(dataList);
                sendStringMessageAll(sendJsonToString(recordData.getPayloadType(), sendData, null, null), false);
            } else if (BGAN_SIGNAL_CONFIG_STATUS_KEY.equals(record.key())) {
                RecordData recordData = getRecordXml(record.value().toString());
                if (recordData == null) return;
                Integer payloadType = recordData.getPayloadType();
                String data = recordData.getStrData();
                JSONObject jo = FastJsonUtil.stringToFastJson(data);
                if (jo == null) return;
                if (STRICT_CONTROL.equals(payloadType)) {
                    strictControlService.handleSignalParse(jo);
                }
            } else if (NARROW_BEAM_INFO.equals(record.key())) {
                RecordData recordData = getRecordXml(record.value().toString());
                if (recordData == null) return;
                Integer payloadType = recordData.getPayloadType();

                if (NARROW_FWD_FREQ_INFO_1A.equals(payloadType)) {
                    BeanInfoVO beanInfoVO = JSONObject.parseObject(recordData.getStrData(), BeanInfoVO.class);
                    NarrowFreqInfoVO narrowFreqInfoVO = spotBeamInfoService.addFwdSpotBeamInfo(beanInfoVO);
                    WsServerEndpoint.sendStringMessageByTopic(WebSocketConstant.NARROW_FREQ_INFO, sendJsonToString(payloadType, narrowFreqInfoVO, null, null));
                }else if (NARROW_RET_FREQ_INFO_1B.equals(payloadType)) {
                    BeanInfoVO beanInfoVO = JSONObject.parseObject(recordData.getStrData(), BeanInfoVO.class);
                    NarrowFreqInfoVO narrowFreqInfoVO = spotBeamInfoService.addRetSpotBeamInfo(beanInfoVO);
                    WsServerEndpoint.sendStringMessageByTopic(WebSocketConstant.NARROW_FREQ_INFO, sendJsonToString(payloadType, narrowFreqInfoVO, null, null));
                }
            }
        } catch (Exception e) {
            log.error("ON BGAN SIGNAL EXCEPTION:{},record:{}", e, record);
        }
    }

    @KafkaListener(topics = TOPIC_BGANSIGNAL, groupId = SIGNAL_GROUP)
    public void onSignalMessage(ConsumerRecord<String, Object> record) {
        try {
            if (record == null) return;
            //超过5min的数据就不处理
            if ((System.currentTimeMillis() - record.timestamp()) > 5 * 60 * 1000) return;
            if (SIGNAL_KEY.equals(record.key())) {
                RecordData recordData = getRecordXml(record.value().toString());
                if (recordData == null) return;
                Integer payloadType = recordData.getPayloadType();
                if (SIGNAL_DATA.equals(payloadType)) {
                    //信令信息
                    sendStringMessageAll(sendJsonToString(recordData.getPayloadType(), signalDataService.handleStrXml(recordData.getStrData()), null, null), false);
                }
            }
        } catch (Exception e) {
            log.error("ON SIGNAL MESSAGE EXCEPTION", e);
        }
    }

    @KafkaListener(topics = TOPIC_ATTACK, groupId = COMMON_GROUP)
    public void onAttackMessage(ConsumerRecord<String, Object> record) {
        try {
            if (Objects.isNull(record)) return;
            if (SATELLITE_ISSUE_TASK.equals(record.key())) {
                SaveOrEditTaskDTO taskDTO = JSONObject.parseObject(record.value().toString(), SaveOrEditTaskDTO.class);
                taskDTO.setImei(taskDTO.getImeisv());
                log.info("接收到终端/卫星下发任务！武器任务ID:{}", taskDTO.getTaskId());
                taskService.satelliteIssueTask(taskDTO);
                KafkaRunnerStatus attackStatus = attackRunnerService.getKafkaRunnerStatus();
                ArrayList<String> taskIds = new ArrayList<>();
                taskIds.add(taskDTO.getTaskId());
                attackStatus.setRunTaskIdList(taskIds);
                redisCache.setCacheObject(RedisConstants.REDIS_KAFKA_ATTACK_STATUS, attackStatus, RedisConstants.REDIS_KAFKA_ATTACK_STATUS_TIMEOUT, TimeUnit.SECONDS);
                logger.info("Kafka上报新增装填发射模块内主动添加状态：{}时间：{}", attackStatus, new Date());
                sendStringMessageAll(sendJsonToString(ISSUE_TASK_TOPIC, null, null, null), false);
            }
            if (ATTACK_REQUEST.equals(record.key())) {
                RecordData recordData = getRecordXml(record.value().toString());
                if (recordData == null) return;
                Integer payloadType = recordData.getPayloadType();
                String data = recordData.getStrData();
                if (StringUtils.isEmpty(data)) return;
                if (ATTACK_2_USER_PARAM_REQ.equals(payloadType)) {
                    safetyParamConfigService.handleSafetyParam(JSONObject.parseObject(data, SimulateUserParam.class));
                }
            }
            if (ATTACK_STATUS_KEY.equals(record.key())) {
                RecordData recordData = getRecordXml(record.value().toString());
                if (recordData == null) return;
                Integer payloadType = recordData.getPayloadType();
                String data = recordData.getStrData();
                JSONObject jo = FastJsonUtil.stringToFastJson(data);
                if (jo == null) return;
                if (ATTACK_RUNNER.equals(payloadType)) {
                    attackRunnerService.handleAttackRunner(jo, ATTACK_RUNNER);
                    return;
                }
                if (ATTACK_RUNNER_START.equals(payloadType)) {
                    attackRunnerService.handleAttackRunner(jo, ATTACK_RUNNER_START);
                    return;
                }
                if (ATTACK_RUNNER_STOP.equals(payloadType)) {
                    attackRunnerService.handleAttackRunner(jo, ATTACK_RUNNER_STOP);
                    return;
                }
                if (ATTACK_TASK.equals(payloadType)) {
                    //命令下发状态
//                    root["success"] = (int)isSuccess;
//                    root["case"] = (int)respCase;
//                    root["attackRunnerId"] = m_attackRunnerId;
//                    //root["status"] = (int)m_simulateRun;
//                    root["attackRunnerType"] = (int)m_simulateTaskType;
//                    root["taskId"] = taskId;
                    return;
                }
                if (ATTACK_SITUATION.equals(payloadType)) {
                    JSONArray channelList = JSONArray.parseArray(jo.getString(FPGA_RECV_CHANNAL_STATUS));
                    JSONArray attackList = JSONArray.parseArray(jo.getString(FPGA_SEND_CHANNEL_STATUS));
                    Map<String, Object> map = new HashMap<>();
                    map.put("channelList", channelList);
                    map.put("attackList", attackList);
                    ObjectMapper mapper = new ObjectMapper();
                    String sendData = mapper.writeValueAsString(map);
                    sendStringMessageAll(sendJsonToString(payloadType, sendData, null, null), false);
                    return;
                }
                if (ATTACK_DATA.equals(payloadType)) {
                    sendStringMessageAll(sendJsonToString(payloadType, attackSignalDataService.handleAttackSignalData(recordData.getStrData()), null, null), false);
                    return;
                }
                if (ATTACK_STATUS.equals(payloadType)) {
                    attackRunnerService.verifyAttackStatus(recordData.getStrData());
                    return;
                }
                if (ATTACK_TASK_1_STATUS.equals(payloadType)) {
                    taskService.handleTask(jo);
                    return;
                }
                if (ATTACK_TASK_2_STATUS.equals(payloadType)) {
                    taskService.handleTask(jo);
                    return;
                }
                if (ATTACK_TASK_3_STATUS.equals(payloadType)) {
                    taskService.handleTask(jo);
                    return;
                }
                if (ATTACK_TASK_1_USER_STATUS.equals(payloadType)) {
                    //传递的结点
                    taskProcessEvalService.handleTaskProcessEval(jo);
                    return;
                }
                if (ATTACK_TASK_2_USER_STATUS.equals(payloadType)) {
                    adsorbUserService.handleAdsorbUser(data);
                    return;
                }
                if (RET_SIGNAL_DATA.equals(payloadType)) {
                    txSignalDataService.handleTxSignalData(jo);
                    return;
                }
                if (B_ATTACK_BEAR_TYPE_SIM_STATUS.equals(payloadType)) {
                    BearTypeSimStatus bearTypeSimStatus = JSONObject.parseObject(data, BearTypeSimStatus.class);
                    if (bearTypeSimStatus != null) devOpsService.updateStatusForSendDataByBearType(bearTypeSimStatus);
                }
                if (ATTACK_I_TRACKING_STATUS.equals(payloadType)) {
                    sendStringMessageAll(sendJsonToString(payloadType, JSONObject.parseObject(recordData.getStrData()), null, null), false);
                }
            }
        } catch (Exception e) {
            log.error("Attack Exception", e);
        }
    }


    /**
     * 监听运维运控上报的状态，其中包括 FPGA温度电压 CPU温度电压
     * 服务器的CPU，磁盘，内存等使用情况
     *
     * @param record
     */
    @KafkaListener(topics = {TOPIC_HS_STATUS}, groupId = COMMON_GROUP)
    public void onHSStatusMessage(ConsumerRecord<String, Object> record) {
        try {
            if (HS_WEAPON_TASK_MANAGER_KEY.equals(record.key())) {
                System.out.println();
            }
            // 信息有效性检验
            if (record == null || StringUtils.isEmpty(record.key()) || record.value() == null) return;
            RecordStructure item = JSONObject.parseObject(record.value().toString(), RecordStructure.class);
            if (item == null) return;
            JSONObject object = (JSONObject) item.getData();

            switch (record.key()) {
                case HS_HARDWARE_STATUS_KEY: { // 收发设备主机硬件状态
                    if (object.containsKey(TMP_AND_VOLTAGE)) {//硬件信息 包括温度电压信息
                        List<ChipInfo> tmpAndVoltageList = JSONObject.parseArray(object.getString(TMP_AND_VOLTAGE)
                                , ChipInfo.class);
                        systemMonitorService.updateTemperatureAndVoltageStatus(tmpAndVoltageList);
                        sendStringMessageAll(sendJsonToString(PayloadType.PAYLOAD_TYPE_TMP_AND_VOLTAGE.getType()
                                , systemMonitorService, null, null), true);
                    }
                    if (object.containsKey(MACHINE_INFO)) { // D2000 运行状态信息
                        List<MachineInfo> machineInfoList = JSONObject.parseArray(object.getString(MACHINE_INFO)
                                , MachineInfo.class);
                        systemMonitorService.updateMachineStatus(machineInfoList);
                        sendStringMessageAll(sendJsonToString(PayloadType.PAYLOAD_TYPE_MACHINE_INFO.getType()
                                , systemMonitorService, null, null), true);
                    }
                    //TODO 新增 ADDA信息展示
                    if (object.containsKey(ADDA_INFO)) {
                        ADDAInfo addaInfo = JSONObject.parseObject(object.getString(ADDA_INFO)
                                , ADDAInfo.class);
                        systemMonitorService.handleAddaInfo(addaInfo);
                    }
                    if (object.containsKey(POWER_AMPLIFIER_INFO_LIST)) {
                        // 信号链路状态 主要是功放状态
                        List<SignalChainStatus> signalChainStatusList = JSONObject.parseArray(object.getString(POWER_AMPLIFIER_INFO_LIST), SignalChainStatus.class);
//                        systemMonitorService.updateSignalChainStatus(signalChainStatusList);
                        systemMonitorService.handlePowerAmplifier(signalChainStatusList);
                    }
                    if (object.containsKey(FLEET_ANTENNA_INFO_LIST)) {
                        // 天线状态
                        List<FleetAntennaStatus> fleetAntennaStatusList = JSONObject.parseArray(object.getString(FLEET_ANTENNA_INFO_LIST), FleetAntennaStatus.class);
                        systemMonitorService.handleFleetAntenna(fleetAntennaStatusList);
                    }
                }
                break;
//                case HS_SIGNAL_CHAIN_STATUS_KEY: { // 信号链路状态 主要是功放状态
//                    List<SignalChainStatus> signalChainStatusList = JSONObject.parseArray(object.toJSONString(),
//                            SignalChainStatus.class);
//                    systemMonitorService.updateSignalChainStatus(signalChainStatusList);
//                }
//                break;
                case HS_MAINTENANCE_SOFT_STATUS_KEY: { // 运维运控服务运行状态信息
                    systemMonitorService.updateServiceStatus(AppModular.MAINTENANCE, object);
                }
                break;
                case HS_B_SIGNAL_DECODE_SOFT_STATUS_KEY: { // 信令解析服务运行状态信息
                    systemMonitorService.updateServiceStatus(AppModular.BGAN_SIGNAL_DECODE, object);
                }
                break;
                case HS_ATTACK_SOFT_STATUS_KEY: { // 装填瞄准服务运行状态信息
                    systemMonitorService.updateServiceStatus(AppModular.BGAN_ATTACK, object);
                }
                break;
                case HS_DATA_RESTORE_SOFT_STATUS_KEY: { // 信息还原服务运行状态信息
                    systemMonitorService.updateServiceStatus(AppModular.DATA_RESTORE, object);
                }
                break;
                case HS_WEAPON_TASK_MANAGER_KEY: { // 任务下发适配软件
                    systemMonitorService.updateServiceStatus(AppModular.WEAPON_TASK_MANAGER, object);
                }
                break;
            }
        } catch (Exception e) {
            log.error("HSStatus Exception", e);
        }
    }


    //武器任务下发
    @KafkaListener(topics = KafkaConstants.WEAPON_TASK_ISSUE, groupId = COMMON_GROUP)
    public void weaponTaskIssue(ConsumerRecord<String, Object> record) {
        logger.info("接收到下发武器任务，record:{}", record);
        SaveOrEditTaskDTO task = JSONObject.parseObject(record.value().toString(), SaveOrEditTaskDTO.class);
        task.setImei(task.getImeisv());
        Integer channelNo = attackChannelService.getChannelNo();
        logger.info("自动分配到通道，channelNo:{}", channelNo);
        if (Objects.isNull(channelNo)) {
            logger.info("没有通道可用返回终止");
            task.setStatus(10);
            producerService.sendMessageByTop(KafkaConstants.FEED_BACK_WEAPON_TASK_STATUS, JSONObject.toJSONString(task));
            return;
        }
        taskService.saveTaskVO(task);
        logger.info("处理完成下发到前端，task:{}", task);
        sendStringMessageAll(sendJsonToString(ISSUE_TASK_TOPIC, task, null, null), false);
    }

    //查询武器位置
    @KafkaListener(topics = KafkaConstants.GET_WEAPON_POSITION, groupId = COMMON_GROUP)
    public void getWeaponPosition(ConsumerRecord<String, Object> record) {
        log.info("接收到查询武器位置！，offset:{}", record.offset());
        DeviceLocation deviceLocation = deviceLocationService.get();
        producerService.sendMessageByTop(KafkaConstants.FEED_BACK_WEAPON_POSITION, JSONObject.toJSONString(deviceLocation));
    }

    //修改武器任务状态
    @KafkaListener(topics = KafkaConstants.WEAPON_TASK_STATUS_CHANGE, groupId = COMMON_GROUP)
    public void weaponTaskStatusChange(ConsumerRecord<String, Object> record) {
        SaveOrEditTaskDTO taskDTO = JSONObject.parseObject(record.value().toString(), SaveOrEditTaskDTO.class);
        if (null == taskDTO.getWeaponTaskId()) {
            return;
        }
        log.info("修改武器任务状态！武器任务ID:{}", taskDTO.getTaskId());
        // TODO 无暂停，一律终止
        List<String> taskIdList = taskService.selectTaskIdByWeaponTaskIdList(taskDTO.getWeaponTaskId());
        if (taskIdList.size() == 0) {
            return;
        }
        taskIdList.forEach(taskId -> {
            taskDTO.setTaskId(taskId);
            taskService.suspendTask(taskDTO);
        });
        sendStringMessageAll(sendJsonToString(ISSUE_TASK_TOPIC, null, null, null), false);
    }

    //修改设置心跳发送时间
    @KafkaListener(topics = KafkaConstants.SET_HEART_TIME, groupId = COMMON_GROUP)
    public void setHeartTime(ConsumerRecord<String, Object> record) {
        Integer heartTime = Integer.parseInt(record.value().toString());
        log.info("接收到设置心跳发送时间！{}", heartTime);
        redisCache.setCacheObject(RedisConstants.SEND_HS_SYSTEM_STATUS_TIME, heartTime);
    }


    // 接收到终端/卫星下发任务
    @KafkaListener(topics = KafkaConstants.SATELLITE_ISSUE_TASK, groupId = COMMON_GROUP)
    public void satelliteIssueTask(ConsumerRecord<String, Object> record) {
//        SaveOrEditTaskDTO taskDTO = JSONObject.parseObject(record.value().toString(), SaveOrEditTaskDTO.class);
//        log.info("接收到终端/卫星下发任务！武器任务ID:{}", taskDTO.getTaskId());
//        taskService.satelliteIssueTask(taskDTO);
//        sendStringMessageAll(sendJsonToString(ISSUE_TASK_TOPIC,null,null,null),false);
    }

    private RecordData getRecordXml(String record) {
        try {
            JSONObject jsonObject = FastJsonUtil.stringToFastJson(record);
            if (jsonObject == null) return null;
            Integer payloadType = jsonObject.getInteger(PAYLOAD_TYPE);
            if (payloadType == null) return null;
            RecordData recordXml = new RecordData();
            recordXml.setPayloadType(payloadType);
            recordXml.setStrData(jsonObject.getString(DATA));
            return recordXml;
        } catch (Exception e) {
            log.error(e.toString());
            return null;
        }
    }

    @Data
    public static class RecordData {

        private Integer payloadType;

        private String strData;
    }

}
