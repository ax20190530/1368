package com.hssystem.service.system.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.hssystem.common.constant.ConfigKeyConstants;
import com.hssystem.common.kafka.model.*;
import com.hssystem.common.kafka.service.ProducerService;
import com.hssystem.common.minio.service.MinioService;
import com.hssystem.common.redis.RedisCache;
import com.hssystem.common.socket.SocketService;
import com.hssystem.config.FileConfig;
import com.hssystem.dto.system.DataCollectDTO;
import com.hssystem.model.bganAttack.FecDataHistory;
import com.hssystem.model.system.SysConfig;
import com.hssystem.service.bganAttack.AttackRunnerService;
import com.hssystem.service.bganAttack.impl.FecDataHistoryServiceImpl;
import com.hssystem.service.sysUser.SysConfigService;
import com.hssystem.service.sysUser.TcpInputService;
import com.hssystem.service.system.DevOpsService;
import com.hssystem.utils.BeanUtils;
import com.hssystem.utils.FastJsonUtil;
import com.hssystem.utils.FileUtil;
import com.hssystem.utils.StringUtils;
import com.hssystem.vo.sysUser.PowerAmplifierInfo;
import com.hssystem.vo.system.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.*;

import static com.hssystem.common.constant.ConfigKeyConstants.*;
import static com.hssystem.common.constant.RedisConstants.*;
import static com.hssystem.common.constant.RunnerConstants.*;
import static com.hssystem.common.constant.RunnerConstants.WORKING_MODE_2;
import static com.hssystem.common.constant.TaskConstants.Task_Running_Status;
import static com.hssystem.common.constant.TaskConstants.Task_Stop_Status;
import static com.hssystem.common.ws.WsServerEndpoint.sendJsonToString;
import static com.hssystem.common.ws.WsServerEndpoint.sendStringMessageAll;

@Service
@Slf4j
public class DevOpsServiceImpl implements DevOpsService {

    private static final String UploadFolderPath = "/bgan-system/FPGAProcessFile/"; // minio 服务器路径

    private FPGADataSaveInfo lastFPGADataSaveInfo = new FPGADataSaveInfo();

    private SendDataByBearTypeStatusVO lastSendDataByBearTypeStatusVo = new SendDataByBearTypeStatusVO();

    // 下发通道配置应用是否成功
    public static Boolean issueFpgaChannelConfig = false;

    @Resource
    ProducerService producerService;
    @Resource
    SysConfigService sysConfigService;
    @Resource
    MinioService minioService;
    @Resource
    private RedisCache redisCache;
    @Resource
    FecDataHistoryServiceImpl fecDataHistoryService;
    @Resource
    private AttackRunnerService attackRunnerService;
    @Resource
    private SocketService socketService;
    @Resource
    private TcpInputService tcpInputService;

    @Override
    public boolean startCollectData(DataCollectDTO dataCollectDTO) {
        if (lastFPGADataSaveInfo.isStartSaveData()) { // 已经在采集状态，需要先停止采集，再进行下次采集
            stopCollectData();
        }
        FPGADataSaveInfo fpgaDataSaveInfo = new FPGADataSaveInfo();
        fpgaDataSaveInfo.setStartSaveData(true);
        fpgaDataSaveInfo.setDataFolder(dataCollectDTO.getDataFolder());
        fpgaDataSaveInfo.setDataInfoList(dataCollectDTO.getDataInfoList());
        boolean ret = producerService.commandFPGADaTa(fpgaDataSaveInfo);
        if (ret) {
            lastFPGADataSaveInfo = fpgaDataSaveInfo;
            log.info("start collect data success. " + dataCollectDTO);
        } else {
            log.warn("start collect data failed. " + dataCollectDTO);
        }
        return ret;
    }

    @Override
    public boolean stopCollectData() {
        lastFPGADataSaveInfo.setStartSaveData(false);
        FPGADataSaveInfo fpgaDataSaveInfo = new FPGADataSaveInfo();
        fpgaDataSaveInfo.setStartSaveData(false);
        return producerService.commandFPGADaTa(fpgaDataSaveInfo);
    }

    @Override
    public FPGADataSaveInfo getCollectDataStatus() {
        return lastFPGADataSaveInfo;
    }

    @Override
    public FecDataHistory uploadFileForBearType(MultipartFile file, Integer bearTypeId) {
        List<FECData> fecDataList = new ArrayList<>();
        try {
            BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream(), "UTF-8"));
            String line = null;
            while ((line = reader.readLine()) != null) {
                String[] data = line.split(" ");
                if (data.length >= 2) {
                    FECData fecData = new FECData();
                    fecData.setUWType(Integer.parseInt(data[0].trim()));
                    fecData.setFECDataContent(data[1].trim());
                    fecDataList.add(fecData);
                }
            }
        } catch (Exception ex) {
            throw new RuntimeException("uploadFileForBearType error:" + ex.getMessage());
        }

        FecDataHistory fecDataHistory = new FecDataHistory();
        fecDataHistory.setBearTypeId(bearTypeId);
        fecDataHistory.setName(file.getOriginalFilename());
        fecDataHistory.setData(JSONObject.toJSONString(fecDataList));
        return fecDataHistory;
    }

    @Override
    public boolean startSendDataByBearType(BearTypeDataSendInfo bearTypeDataSendInfo) {
        // TODO 数据有效性验证
        if (bearTypeDataSendInfo == null || bearTypeDataSendInfo.getBearType() == null
                || bearTypeDataSendInfo.getFECDataList() == null || bearTypeDataSendInfo.getFECDataList().size() == 0) {
            return false;
        }

        // 如果已经在发送状态，先停止
        if(Task_Running_Status.equals(lastSendDataByBearTypeStatusVo.getStatus())){
            log.info("already sending bear type data, stop it first.");
            stopSendDataByBearType();
        }

        bearTypeDataSendInfo.setId(System.currentTimeMillis());
        // 发送kafka给装填模块
        boolean ret = producerService.commandBearTypeData(bearTypeDataSendInfo);
        if (ret) {
            lastSendDataByBearTypeStatusVo.setBearTypeId(bearTypeDataSendInfo.getBearType());
            lastSendDataByBearTypeStatusVo.setFreq(bearTypeDataSendInfo.getFreq());
            lastSendDataByBearTypeStatusVo.setStatus(Task_Running_Status);
            lastSendDataByBearTypeStatusVo.setDirection(bearTypeDataSendInfo.getDirection());
            lastSendDataByBearTypeStatusVo.setSbbFlag(bearTypeDataSendInfo.getSbbFlag());
            lastSendDataByBearTypeStatusVo.setFECDataId(bearTypeDataSendInfo.getFECDataId());
            lastSendDataByBearTypeStatusVo.setSendLog(new ArrayList<String>());
            lastSendDataByBearTypeStatusVo.setId(bearTypeDataSendInfo.getId());
            lastSendDataByBearTypeStatusVo.addSendLog("下发发射任务...");
            log.info("start send data success. {}", bearTypeDataSendInfo);
        } else {
            log.warn("start send data failed. {}", bearTypeDataSendInfo);
        }
        return ret;
    }

    @Override
    public boolean stopSendDataByBearType() {
        BearTypeDataSendInfo bearTypeDataSendInfo = new BearTypeDataSendInfo();
        bearTypeDataSendInfo.setStartSendData(0);
        bearTypeDataSendInfo.setFECDataList(null);
        lastSendDataByBearTypeStatusVo.setStatus(Task_Stop_Status);
        lastSendDataByBearTypeStatusVo.setId(0);
        return producerService.commandBearTypeData(bearTypeDataSendInfo);
    }

    @Override
    public SendDataByBearTypeStatusVO getSendDataByBearTypeStatus() {
        return lastSendDataByBearTypeStatusVo;
    }

    @Override
    public void clearSendDataByBearTypeLog() {
        lastSendDataByBearTypeStatusVo.setSendLog(new ArrayList<>());
    }

    @Override
    public boolean updateStatusForSendDataByBearType(BearTypeSimStatus bearTypeSimStatus) {
        if (bearTypeSimStatus != null) {
            if(lastSendDataByBearTypeStatusVo.getId() != bearTypeSimStatus.getId()) return false;
            if (Task_Running_Status.equals(lastSendDataByBearTypeStatusVo.getStatus())) { // 配置是正在发射中
                if (Task_Running_Status.equals(bearTypeSimStatus.getStatus())) {
                    if (bearTypeSimStatus.getSendCount().intValue() == 0) {
                        lastSendDataByBearTypeStatusVo.addSendLog("准备发射数据...");
                    } else {
                        lastSendDataByBearTypeStatusVo.addSendLog("第" + bearTypeSimStatus.getSendCount().toString() + "次发射数据");
                    }
                } else { //发射停止了
                    if (bearTypeSimStatus.getSendCount().intValue() == 0) {
                        lastSendDataByBearTypeStatusVo.addSendLog("发射数据失败。");
                    } else {
                        lastSendDataByBearTypeStatusVo.addSendLog("发射数据停止。");
                    }
                    log.info("send bear type data status changed {} -> {}", lastSendDataByBearTypeStatusVo.getStatus(), bearTypeSimStatus.getStatus());
                    lastSendDataByBearTypeStatusVo.setStatus(bearTypeSimStatus.getStatus());
                }
            }
        }
        return true;
    }

    @Override
    public FPGAProcessInfoVO uploadBitFileAndPrase(MultipartFile file) {
        String fileName = file.getOriginalFilename();
        String fileType = fileName.substring(fileName.lastIndexOf(".") + 1);
        String titleName = fileName.substring(0, fileName.indexOf("."));
        String uuid = UUID.randomUUID().toString();
        FPGAProcessInfoVO fpgaProcessInfoVO = null;
        String minioFilePath = "";

        //判断是否是zip文件
        if (!fileType.equals("zip")) {
            throw new RuntimeException("上传文件名后缀不为ZIP!");
        }
        try {
            String desPath = FileConfig.getInstance().location + File.separator + uuid.replaceAll("-", "");
            String savePath = FileConfig.getInstance().location + File.separator;
            // 解压zip文件
            FileUtil fileUtil = new FileUtil();
            try {
                FileUtil.unZip(file, desPath, savePath);
            } catch (IOException e) {
                throw new RuntimeException("解压ZIP文件发生异常！");
            }

            // 读取文件
            List<File> fileList = new ArrayList<>();
            fileList = fileUtil.getSubFiles(desPath, fileList);
            for (File oneFile : fileList) {
                if (oneFile.getName().toLowerCase().endsWith(".bit")) {
                    // bit 文件上传
                    minioFilePath = UploadFolderPath + titleName + "/" + oneFile.getName();
                    boolean b = minioService.uploadFile(oneFile.getAbsolutePath(), minioFilePath);
                    if (!b) {
                        throw new RuntimeException("文件上传minio失败！");
                    }
                    // bit文件名称
                    fpgaProcessInfoVO.setName(oneFile.getName());

                } else if (oneFile.getName().toLowerCase().endsWith(".xml")) { //解析处理xml文件
                    try {
                        fpgaProcessInfoVO = parseFPGAInfoXmlFile(oneFile.getAbsolutePath());
                    } catch (Exception e) {
                        throw new RuntimeException("读取XML文件失败！");
                        //LogUtils.error(e.getMessage());
                    }
                }
            }
            if (fpgaProcessInfoVO != null && !StringUtils.isEmpty(minioFilePath)) {
                fpgaProcessInfoVO.setFilePath(minioFilePath);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return fpgaProcessInfoVO;
    }

    /**
     * 解析xml文件
     * @param fileName
     * @return
     */
    private FPGAProcessInfoVO parseFPGAInfoXmlFile(String fileName) {
        //fileName = "E:\\source\\hs-system\\src\\main\\resources\\static\\FPGATemplate.xml";
        JSONObject dataSet = FastJsonUtil.xmlFileToFastJson(fileName);

        FPGAProcessInfoVO processInfoVO = new FPGAProcessInfoVO();
        processInfoVO.setVersion(dataSet.getJSONObject("FPGA").getJSONObject("version").getString("#text"));
        processInfoVO.setDetails(dataSet.getJSONObject("FPGA").getJSONObject("details").getString("#text"));
        processInfoVO.setChannelList(new ArrayList<ChannelInfoVO>());

        JSONArray channels = dataSet.getJSONObject("FPGA").getJSONObject("channels").getJSONArray("channel");
        for (int i = 0; i < channels.size(); i++) {
            ChannelInfoVO channelInfoVO = new ChannelInfoVO();
            channelInfoVO.setType(channels.getJSONObject(i).getJSONObject("type").getString("#text"));
            channelInfoVO.setLabel(channels.getJSONObject(i).getJSONObject("label").getString("#text"));
            channelInfoVO.setCount(channels.getJSONObject(i).getJSONObject("count").getInteger("#text"));
            processInfoVO.getChannelList().add(i, channelInfoVO);
        }
        return processInfoVO;
    }

    @Override
    public FPGAProcessInfoVO getFPGAProcessConfigInfo() {
        SysConfig config = sysConfigService.getConfigValue(ConfigKeyConstants.FPGA_CHANNEL_KEY);
        if (config != null && !StringUtils.isEmpty(config.getConfigValue())) {
            return JSONObject.parseObject(config.getConfigValue(), FPGAProcessInfoVO.class);
        }
        return null;
    }

    @Override
    public BasicConfigVO getBasicConfig() {
        SysConfig config = sysConfigService.getConfigValue(ConfigKeyConstants.BASIC_KEY);
        Optional.ofNullable(config).map(SysConfig::getConfigValue).orElseThrow(()-> new RuntimeException("数据为空！"));
        return JSONObject.parseObject(config.getConfigValue(), BasicConfigVO.class);
    }

    @Override
    public boolean updateBasicConfig(BasicConfigVO basicConfig) {

        // 检测模式是否运行中
        Boolean aBoolean = attackRunnerService.checkRunningStatus(basicConfig.getWorkingMode());
        if (!aBoolean) {
            throw new RuntimeException("当前模式任务正在运行中，请停止！");
        }

        boolean ret = false;
        sysConfigService.updateByKey(ConfigKeyConstants.BASIC_KEY, FastJsonUtil.fastJsonToString(basicConfig));

        // 下发功放设置
        List<PowerAmplifierInfo> powerAmplifierInfos = sysConfigService.selectPowerAmplifierInfoList();
        sysConfigService.sendAmplifierConfigWorkModel(powerAmplifierInfos);

        return ret;
    }

    @Override
    public boolean updateStationConfig(StationConfigVO stationConfigVO) {

        boolean ret = false;
        sysConfigService.updateByKey(ConfigKeyConstants.STATION_CONFIG_KEY, FastJsonUtil.fastJsonToString(stationConfigVO));

        //下发功率
        StationConfig stationConfig = new StationConfig();
        BeanUtils.copyProperties(stationConfigVO,stationConfig);
        BasicConfigVO basicConfig = getBasicConfig();
        Integer workingMode = basicConfig.getWorkingMode();
        if (Objects.isNull(workingMode))return false;
        if (WORKING_MODE_1.equals(workingMode) || WORKING_MODE_3.equals(workingMode))stationConfig.setDa0TotalAttenuation(null);
        if (WORKING_MODE_2.equals(workingMode))stationConfig.setDa1TotalAttenuation(null);
        producerService.commandStation(stationConfig);

        return ret;
    }

    @Override
    public void handleStationConfig(JSONObject jo, Integer payloadType) {
        StationConfigResp resp = new StationConfigResp();
        resp.setGFSJ(jo.getDouble("GFSJ"));
        resp.setJSSJ(jo.getInteger("JSSJ"));
        resp.setAd0RecvAttenuation(jo.getInteger("ad0RecvAttenuation"));
        resp.setAd1RecvAttenuation(jo.getInteger("ad1RecvAttenuation"));
        resp.setDa0SendAttenuation(jo.getInteger("da0SendAttenuation"));
        resp.setDa1SendAttenuation(jo.getInteger("da1SendAttenuation"));
        log.info("StationConfigResp:{}",resp);
        //更新库内的配置然后向前端发一份
        BasicConfigVO basicConfig = getBasicConfig();
        Integer workingMode = basicConfig.getWorkingMode();
        if (Objects.isNull(workingMode))return;
        String key = null;
        if (WORKING_MODE_1.equals(workingMode))key = AMPLIFIER_CONFIG_WORK_MODEL_1;
        if (WORKING_MODE_2.equals(workingMode))key = AMPLIFIER_CONFIG_WORK_MODEL_2;
        if (WORKING_MODE_3.equals(workingMode))key = AMPLIFIER_CONFIG_WORK_MODEL_3;
        if (Objects.isNull(key))return;
        String value = sysConfigService.getValue(key);
        if (Objects.isNull(value))return;

        List<PowerAmplifierInfo> powerAmplifierInfos = JSONArray.parseArray(value, PowerAmplifierInfo.class);
        PowerAmplifierInfo powerAmplifierInfo = null;
        if (WORKING_MODE_1.equals(workingMode) || WORKING_MODE_3.equals(workingMode))powerAmplifierInfo = powerAmplifierInfos.get(0);
        if (WORKING_MODE_2.equals(workingMode))powerAmplifierInfo = powerAmplifierInfos.get(1);
        if (Objects.isNull(powerAmplifierInfo))return;
        powerAmplifierInfo.setGFSJ(resp.getGFSJ());
        powerAmplifierInfo.setJSSJ(resp.getJSSJ());
        String nValue = FastJsonUtil.fastJsonToString(powerAmplifierInfos);
        sysConfigService.updateByKey(key,nValue);
        sendStringMessageAll(sendJsonToString(payloadType, nValue, null, null), false);
    }

    /**
     * 查询是否训练模式
     * @return
     */
    public String getTrainingMode() {
        String trainingMode = redisCache.getCacheObject(TRAINING_MODE);
        if (StringUtils.isNotEmpty(trainingMode))return trainingMode;
        trainingMode = sysConfigService.getValue(TRAINING_MODE);
        if (StringUtils.isEmpty(trainingMode))trainingMode = this.setTrainingMode(DEFAULT_TRAINING_MODE);
        redisCache.setCacheObject(TRAINING_MODE, trainingMode);
        return DEFAULT_TRAINING_MODE;
    }

    /**
     * 设置训练模式
     * @return
     */
    public String setTrainingMode(String trainingMode) {
        sysConfigService.updateByKey(TRAINING_MODE,trainingMode);
        redisCache.setCacheObject(TRAINING_MODE, trainingMode);
        return trainingMode;
    }


    /**
     * 查询波束控制模式
     * @return
     */
    public String getSpotBeamControlMode() {
        String spotBeamControlMode = redisCache.getCacheObject(SPOT_BEAM_CONTROL_MODE);
        if (StringUtils.isNotEmpty(spotBeamControlMode))return spotBeamControlMode;
        spotBeamControlMode = sysConfigService.getValue(SPOT_BEAM_CONTROL_MODE);
        if (StringUtils.isEmpty(spotBeamControlMode))spotBeamControlMode = this.setSpotBeamControlMode(DEFAULT_TRAINING_MODE);
        redisCache.setCacheObject(SPOT_BEAM_CONTROL_MODE, spotBeamControlMode);
        return DEFAULT_TRAINING_MODE;
    }

    /**
     * 设置波束控制模式
     * @return
     */
    public String setSpotBeamControlMode(String spotBeamControlMode) {
        sysConfigService.updateByKey(SPOT_BEAM_CONTROL_MODE,spotBeamControlMode);
        redisCache.setCacheObject(SPOT_BEAM_CONTROL_MODE, spotBeamControlMode);
        return spotBeamControlMode;
    }

    @Override
    public Integer getSendHsStatusTime() {
        Integer sendTime = redisCache.getCacheObject(SEND_HS_SYSTEM_STATUS_TIME);
        if (StringUtils.isNotEmpty(sendTime))return sendTime;
        String value = sysConfigService.getValue(SEND_HS_SYSTEM_STATUS_TIME);
        if (StringUtils.isEmpty(value))sendTime = this.setSendHsStatusTime(DEFAULT_SEND_HS_SYSTEM_STATUS_TIME);
        else sendTime = Integer.valueOf(value);
        redisCache.setCacheObject(SEND_HS_SYSTEM_STATUS_TIME, sendTime);
        return sendTime;
    }

    /**
     * 设置发送系统状态间隔时间
     * @return
     */
    public Integer setSendHsStatusTime(Integer sendTime) {
        sysConfigService.updateByKey(SEND_HS_SYSTEM_STATUS_TIME, String.valueOf(sendTime));
        redisCache.setCacheObject(SEND_HS_SYSTEM_STATUS_TIME, String.valueOf(sendTime));
        return sendTime;
    }
}
