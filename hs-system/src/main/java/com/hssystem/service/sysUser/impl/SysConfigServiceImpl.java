package com.hssystem.service.sysUser.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hssystem.common.constant.ConfigKeyConstants;
import com.hssystem.common.constant.KafkaConstants;
import com.hssystem.common.enums.PayloadType;
import com.hssystem.common.kafka.model.Producer;
import com.hssystem.common.kafka.model.RecordStructure;
import com.hssystem.common.kafka.service.ProducerService;
import com.hssystem.common.redis.RedisCache;
import com.hssystem.dto.sysUser.DataManageDTO;
import com.hssystem.dto.sysUser.SysConfigSaveDTO;
import com.hssystem.mapper.bgan.IpMapper;
import com.hssystem.mapper.bgan.SignalDataMapper;
import com.hssystem.mapper.bgan.SmsMapper;
import com.hssystem.mapper.bgan.SpeechMapper;
import com.hssystem.mapper.bganAttack.AttackRunnerMapper;
import com.hssystem.mapper.bganAttack.AttackSignalDataMapper;
import com.hssystem.mapper.bganAttack.TaskMapper;
import com.hssystem.mapper.bganAttack.TxSignalDataMapper;
import com.hssystem.mapper.sysUser.OperatorLogMapper;
import com.hssystem.mapper.sysUser.SysLogMapper;
import com.hssystem.model.sysUser.SysLog;
import com.hssystem.model.system.SignalChainStatus;
import com.hssystem.model.system.SysConfig;
import com.hssystem.mapper.sysUser.SysConfigMapper;
import com.hssystem.scheduled.*;
import com.hssystem.service.sysUser.SysConfigService;
import com.hssystem.service.system.SystemMonitorService;
import com.hssystem.utils.BeanUtils;
import com.hssystem.utils.FastJsonUtil;
import com.hssystem.utils.StringUtils;
import com.hssystem.vo.sysUser.AlarmConfigVO;
import com.hssystem.vo.sysUser.AntennaInfo;
import com.hssystem.vo.sysUser.PowerAmplifierInfo;
import com.hssystem.vo.system.BasicConfigVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.*;
import java.util.*;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;


/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author xxxx
 * @since 2024-07-15
 */
@Service
@Slf4j
public class SysConfigServiceImpl extends ServiceImpl<SysConfigMapper, SysConfig> implements SysConfigService {

    @Resource
    SysConfigMapper mapper;
    @Resource
    private ProducerService producerService;
    @Resource
    private RedisCache redisCache;
    @Resource(name = "scheduledExecutorService")
    private ScheduledExecutorService scheduledExecutorService;
    @Resource
    private SysLogMapper sysLogMapper;
    @Resource
    private OperatorLogMapper operatorLogMapper;
    @Resource
    private IpMapper ipMapper;
    @Resource
    private SmsMapper smsMapper;
    @Resource
    private SpeechMapper speechMapper;
    @Resource
    private SignalDataMapper signalDataMapper;
    @Resource
    private AttackRunnerMapper attackRunnerMapper;
    @Resource
    private TaskMapper taskMapper;
    @Resource
    private TxSignalDataMapper txSignalDataMapper;
    @Resource
    private AttackSignalDataMapper attackSignalDataMapper;
    @Value("${upload.location}")
    public String location;
    @Resource
    private SystemMonitorService systemMonitorService;


    /**
     * 获取告警配置信息
     *
     * @return
     */
    @Override
    public AlarmConfigVO getAlarmConfig() {
        LambdaQueryWrapper<SysConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(SysConfig::getUpdateTime);
        SysConfig config = mapper.selectOne(wrapper.eq(SysConfig::getConfigKey, ConfigKeyConstants.ALARM_CONFIG_KEY));
        if (config != null && !StringUtils.isEmpty(config.getConfigValue())) {
            // 已存在告警配置，直接返回
            return JSONObject.parseObject(config.getConfigValue(), AlarmConfigVO.class);
        } else {
            // 不存在配置创建告警配置并返回
            AlarmConfigVO alarmConfigVO = new AlarmConfigVO();
            alarmConfigVO.setCpu(80);
            alarmConfigVO.setDisk(10);
            alarmConfigVO.setTemperature(70);
            alarmConfigVO.setMem(80);
            config = new SysConfig();
            config.setConfigKey(ConfigKeyConstants.ALARM_CONFIG_KEY);
            config.setConfigValue(alarmConfigVO.toString());
            mapper.insert(config);
            log.warn("No config");
            return alarmConfigVO;
        }
    }

    /**
     * 根据配置Key更新相应的配置信息
     *
     * @param key
     * @param value
     * @return
     */
    @Override
    public boolean updateByKey(String key, String value) {
        SysConfig configValue = getConfigValue(key);
        if (Objects.isNull(configValue)){
            SysConfig config = new SysConfig();
            config.setConfigKey(key);
            config.setConfigValue(value);
            return save(config);
        }
        LambdaUpdateWrapper<SysConfig> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(SysConfig::getConfigKey, key);
        wrapper.set(SysConfig::getConfigValue, value);
        return update(wrapper);
    }

    /**
     * 根据配置Key获取相应的配置信息
     *
     * @param key
     * @return
     */
    @Override
    public SysConfig getConfigValue(String key) {
        if (StringUtils.isEmpty(key))return null;
        LambdaQueryWrapper<SysConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysConfig::getConfigKey, key);
        return mapper.selectOne(wrapper);
    }

    @Override
    public String getValue(String key){
        if (StringUtils.isEmpty(key))return null;
        SysConfig configValue = this.getConfigValue(key);
        if (Objects.isNull(configValue))return null;
        return configValue.getConfigValue();
    }

    /**
     * 获取当前工作模式
     * @return
     */
    public Integer getWorkModel(){
        String value = getValue(ConfigKeyConstants.BASIC_KEY);
        BasicConfigVO basicConfigVO = JSONObject.parseObject(value, BasicConfigVO.class);
        return basicConfigVO.getWorkingMode();
    }

    /**
     * 保存功放配置
     * @param saveDTO
     */
    @Override
    public void savePowerAmplifierInfoList(SysConfigSaveDTO saveDTO) {
        try {
            SysConfig sysConfig = this.save(saveDTO);
            // getBasicConfig 调用当前工作工作模式判断
            Integer workingModel = getWorkModel();

            if (saveDTO.getConfigKey().contains(workingModel.toString())){
                this.sendAmplifierConfigWorkModel(JSONArray.parseArray(sysConfig.getConfigValue(),PowerAmplifierInfo.class));
            }
        } catch (Exception e) {
            log.error("数据配置添加失败！数据值：{}", saveDTO);
            e.printStackTrace();
        }
    }

    /**
     * 保存天线配置
     * @param saveDTO
     */
    @Override
    public void saveAntennaInfo(SysConfigSaveDTO saveDTO) {
        try {
            SysConfig sysConfig = this.save(saveDTO);
            this.sendAntennaConfig(JSONArray.parseArray(sysConfig.getConfigValue(), AntennaInfo.class));
        } catch (Exception e) {
            log.error("数据配置添加失败！数据值：{}", saveDTO);
            e.printStackTrace();
        }
    }

    /**
     * 保存配置
     *
     * @param saveDTO
     */
    public SysConfig save(SysConfigSaveDTO saveDTO) {
        SysConfig config = BeanUtils.copBean(saveDTO, SysConfig.class);
        updateByKey(config.getConfigKey(),config.getConfigValue());
        return config;
    }



    /**
     * 发送功放配置
     * @param sysConfigValue
     */
    public void sendAmplifierConfigWorkModel(List<PowerAmplifierInfo> sysConfigValue) {
        Producer producer = new Producer();
        producer.setTopic(KafkaConstants.TOPIC_MONITOR_COMMAND);
        producer.setKey(KafkaConstants.TOPIC_MAINTENANCE);

        JSONObject powerAmplifierInfoList = new JSONObject();
        powerAmplifierInfoList.put("powerAmplifierInfoList", sysConfigValue);

        RecordStructure recordStructure = new RecordStructure();
        recordStructure.setData(powerAmplifierInfoList);
        recordStructure.setPayloadType(PayloadType.DATA_RESTORE_SOFT_MONITOR_COMMAND.getType());
        recordStructure.setSerialNum(0);
        recordStructure.setSendTime(0L);
        JSONObject jsonObject = FastJsonUtil.objectToFastJson(recordStructure);
        producer.setMessage(JSONObject.toJSONString(recordStructure));
        producerService.command(producer);

    }

    /**
     * 发送天线配置
     * @param sysConfigValue
     */
    public void sendAntennaConfig(List<AntennaInfo> sysConfigValue) {
        Producer producer = new Producer();
        producer.setTopic(KafkaConstants.TOPIC_MONITOR_COMMAND);
        producer.setKey(KafkaConstants.TOPIC_MAINTENANCE);

        JSONObject antennaInfo = new JSONObject();
        antennaInfo.put("fleetAntennaInfoList", sysConfigValue);

        RecordStructure recordStructure = new RecordStructure();
        recordStructure.setData(antennaInfo);
        recordStructure.setPayloadType(PayloadType.HS_FLEET_ANTENNA_COMMAND.getType());
        recordStructure.setSerialNum(0);
        recordStructure.setSendTime(0L);
        producer.setMessage(JSONObject.toJSONString(recordStructure));
        producerService.command(producer);

    }


    public List<SignalChainStatus> powerAmplifierInfoList() {
        return systemMonitorService.getSignalChainStatus();
    }

    public DataManageDTO getDataManageTimeConfig() {
        String value = this.getValue(ConfigKeyConstants.DATA_MANAGE_KEY);
        if (StringUtils.isEmpty(value)){
            return null;
        }
        return JSONObject.parseObject(value,DataManageDTO.class);
    }


    /**
     * 更改数据管理数据存储时间配置
     *
     * @param saveDTO
     */
    public void setDataManageTimeConfig(DataManageDTO saveDTO) {

        if (Objects.isNull(saveDTO)) {
            throw new RuntimeException("数据管理配置不能为空!");
        }

        SysConfigSaveDTO sysConfigSaveDTO = new SysConfigSaveDTO();
        // 查询数据管理配置是否存在
        SysConfig sysConfig = this.getConfigValue(ConfigKeyConstants.DATA_MANAGE_KEY);
        if (Objects.nonNull(sysConfig)) {
            // 获取数据管理配置
            sysConfigSaveDTO = BeanUtils.copBean(sysConfig, SysConfigSaveDTO.class);
        }
        sysConfigSaveDTO.setConfigKey(ConfigKeyConstants.DATA_MANAGE_KEY);
        sysConfigSaveDTO.setConfigValue(JSONObject.toJSONString(saveDTO));

        this.save(sysConfigSaveDTO);

        // 关闭定时任务
        ScheduledManage.cancelScheduled(ConfigKeyConstants.DATA_MANAGE_KEY);

        if (saveDTO.getIsUse() == 1) {
            this.executeScheduled(saveDTO);
        }
    }

    /**
     * 开启定时任务
     *
     * @param dataManageDTO
     */
    public void executeScheduled(DataManageDTO dataManageDTO) {
        if (Objects.isNull(dataManageDTO))return;
        List<ScheduledFuture<?>> scheduledFutures = new ArrayList<>();

        long initDelay = getDelayUntilHour(1);
        long delay = TimeUnit.DAYS.toSeconds(1);

        DelMessageScheduled delMessageScheduled = new DelMessageScheduled(ipMapper, smsMapper, speechMapper, dataManageDTO.getMessageSaveTime());
        ScheduledFuture<?> messageScheduledFuture = scheduledExecutorService.scheduleWithFixedDelay(
                delMessageScheduled,
                initDelay, delay, TimeUnit.MINUTES);
        delMessageScheduled.run();
        scheduledFutures.add(messageScheduledFuture);

        DelSignalScheduled delSignalScheduled = new DelSignalScheduled(signalDataMapper, dataManageDTO.getSignalSaveTime());
        ScheduledFuture<?> signalScheduledFuture = scheduledExecutorService.scheduleWithFixedDelay(
                delSignalScheduled,
                initDelay, delay, TimeUnit.MINUTES);
        delSignalScheduled.run();
        scheduledFutures.add(signalScheduledFuture);

        DelAttackScheduled delAttackScheduled = new DelAttackScheduled(attackRunnerMapper, taskMapper, txSignalDataMapper, attackSignalDataMapper, dataManageDTO.getAttackSaveTime());
        ScheduledFuture<?> attackScheduledFuture = scheduledExecutorService.scheduleWithFixedDelay(
                delAttackScheduled,
                initDelay, delay, TimeUnit.MINUTES);
        delAttackScheduled.run();
        scheduledFutures.add(attackScheduledFuture);

        DelLogScheduled delLogScheduled = new DelLogScheduled(sysLogMapper, operatorLogMapper, dataManageDTO.getLogSaveTime());
        ScheduledFuture<?> logScheduledFuture = scheduledExecutorService.scheduleWithFixedDelay(
                delLogScheduled,
                initDelay, delay, TimeUnit.MINUTES);
        delLogScheduled.run();
        scheduledFutures.add(logScheduledFuture);

        ScheduledManage.setScheduled(ConfigKeyConstants.DATA_MANAGE_KEY, scheduledFutures);
    }

    /**
     * 计算当前时间距离下一次凌晨1点的秒数
     * @return
     */
    private static long getDelayUntilHour(Integer hour){
        Calendar nextRun = Calendar.getInstance();
        nextRun.set(Calendar.HOUR_OF_DAY,hour);
        nextRun.set(Calendar.MINUTE,0);
        nextRun.set(Calendar.SECOND,0);
        nextRun.set(Calendar.MILLISECOND,0);

        long now = System.currentTimeMillis();
        //如果已经超过了今天1点，那么就设定为明天1点
        if (nextRun.getTimeInMillis() <= now)nextRun.add(Calendar.DAY_OF_MONTH,1);
        return (nextRun.getTimeInMillis() - now) / 1000;
    }

    @Override
    public void stopService(String serviceNamePath) {
        log.info("停止服务：{}",serviceNamePath);
        String[] split = serviceNamePath.split("/");
        String serviceName = split[split.length - 1];
        try {
            Process exec = Runtime.getRuntime().exec("jps -l");
            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(exec.getInputStream()));
            String line;
            while ((line = bufferedReader.readLine()) != null) {
                if (!line.contains(serviceName)) {
                    continue;
                }
                List<String> strings = Arrays.asList(line.split(" "));
                String pid = strings.get(0);
                log.info("获取到PID：{}", pid);
                Process exec1 = Runtime.getRuntime().exec("kill -9 " + pid);
                exec1.waitFor();
                return;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void startService(String serviceNamePath,String serviceNameJar) {
        String[] command = new String[7];
        command[0] = "/usr/bin/java";
        command[1] = "-Xms512m";
        command[2] = "-Xmx1024m";
        command[3] = "-jar";
        command[4] = serviceNamePath.concat(serviceNameJar);
        command[5] = "--spring.config.location=".concat(serviceNamePath).concat("application.yml");
        command[6] = "&";
        log.info("启动服务：{}", command[0].concat(command[1]).concat(command[2]).concat(command[3]).concat(command[4]));
        try {
            ProcessBuilder processBuilder = new ProcessBuilder(command);
            Process start = processBuilder.start();
            new Thread(() -> {
                try (InputStream inputStream = start.getInputStream()) {
                    byte[] buf = new byte[1024];
                    while (inputStream.read(buf) != -1) {

                    }
                } catch (Exception e) {

                }
            }).start();

            new Thread(() -> {
                try (InputStream inputStream = start.getErrorStream()) {
                    byte[] buf = new byte[1024];
                    while (inputStream.read(buf) != -1) {

                    }
                } catch (Exception e) {

                }
            }).start();

//            Process exec1 = Runtime.getRuntime().exec("/usr/bin/java -Xms512m -Xmx1024m -jar " +
//                    serviceNamePath.concat(serviceNameJar) + "--spring.config.location=".concat(serviceNamePath).concat("application.yml") + " &");
//            int i = exec1.waitFor();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void restartService(String serviceNamePath,String serviceNameJar) {
        try {
            this.stopService(serviceNamePath.concat(serviceNameJar));
        }catch (Exception e){

        }
        // 停止服务


        try {
            Thread.sleep(2000);
        }catch (Exception e){
            e.printStackTrace();
        }
        // 启动服务
        this.startService(serviceNamePath,serviceNameJar);
    }

    /**
     * 查询当前运行模式下的功放配置
     * @return
     */
    public List<PowerAmplifierInfo> selectPowerAmplifierInfoList(){
        // 获取当前工作模式设置的功放配置
        SysConfig config = null;

        // 校验功放返回的参数是否正确
        Integer workModel = this.getWorkModel();
        switch (workModel) {
            case 1:
                config = this.getConfigValue(ConfigKeyConstants.AMPLIFIER_CONFIG_WORK_MODEL_1);
                break;
            case 2:
                config = this.getConfigValue(ConfigKeyConstants.AMPLIFIER_CONFIG_WORK_MODEL_2);
                break;
            case 3:
                config = this.getConfigValue(ConfigKeyConstants.AMPLIFIER_CONFIG_WORK_MODEL_3);
                break;
        }
        // 当前系统下发的功放设置
        if (Objects.isNull(config) || StringUtils.isEmpty(config.getConfigValue())) {
            return new ArrayList<>();
        }
        List<PowerAmplifierInfo> chainStatusList = JSONArray.parseArray(config.getConfigValue(), PowerAmplifierInfo.class);
        if (Objects.isNull(chainStatusList)) {
            return new ArrayList<>();
        }
        return chainStatusList;
    }




}
