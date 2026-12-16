package com.hssystem.service.system.impl;

import com.alibaba.fastjson.JSONObject;
import com.hssystem.common.constant.KafkaConstants;
import com.hssystem.common.enums.*;
import com.hssystem.common.kafka.model.*;
import com.hssystem.common.kafka.service.ProducerService;
import com.hssystem.model.system.FleetAntennaStatus;
import com.hssystem.model.system.QueueList;
import com.hssystem.model.system.SignalChainStatus;
import com.hssystem.model.system.StatusAndTime;
import com.hssystem.service.sysUser.SysConfigService;
import com.hssystem.service.sysUser.SysLogService;
import com.hssystem.service.system.SystemMonitorService;
import com.hssystem.vo.sysUser.AlarmConfigVO;
import com.hssystem.vo.sysUser.PowerAmplifierInfo;
import com.sun.management.OperatingSystemMXBean;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import oshi.SystemInfo;
import oshi.hardware.CentralProcessor;

import javax.annotation.Resource;
import java.io.File;
import java.lang.management.ManagementFactory;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.*;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;


@Service
@Slf4j
public class SystemMonitorServiceImpl implements SystemMonitorService {

    @Resource
    private SysConfigService configService;

    @Resource
    private SysLogService sysLogService;

    @Resource
    private ProducerService producerService;

    private AlarmConfigVO alarmConfig;

    private static final String MACHINE_NAME = "SG_STATION";

    @Value("${local-service.weaponTaskManagerPath}")
    public String weaponTaskManagerPath;

    @Value("${local-service.weaponTaskManagerJar}")
    public String weaponTaskManagerJar;

    @Value("${local-service.bganDataRestorePath}")
    public String bganDataRestorePath;

    @Value("${local-service.bganDataRestoreJar}")
    public String bganDataRestoreJar;

    /**
     * 记录设备、芯片、软件模快运行状态
     *
     */
    private Map<String, StatusAndTime> statusMap = new HashMap<>();

    /**
     * 信号链路状态
     */
    private List<SignalChainStatus> signalChainStatusList = new ArrayList<>();
    private final QueueList<SignalChainStatus> queueSignalChainList = new QueueList<>(3);

    /**
     * 信号链路状态
     */
    private List<FleetAntennaStatus> fleetAntennaStatusList = new ArrayList<>();

    private final QueueList<FleetAntennaStatus> queueFleetAntennaList = new QueueList<>(3);

    /**
     * 芯片的温度电压等信息
     */
    private List<ChipInfo> chipInfoList = new ArrayList<ChipInfo>();

    /**
     * ADDA信息
     */
    private ADDAInfo addaInfo = new ADDAInfo();

    /**
     * 设备运行状态（收发设备、便携笔记本）  D2000,  WorkStation, Arm  // 每5秒
     */
    Map<String, MachineInfo> machineInfoMap = new HashMap<>();

    /**
     * 软件模块运行状态
     */
    public Map<String, ServiceInfo> serviceInfoMap = new HashMap<>();
    /**
     * 硬件模块运行状态
     */
    public Map<String, ServiceInfo> facilityMap = new HashMap<>();

    /**
     * 构造方法
     */
    public SystemMonitorServiceImpl() {
        init();
    }

    @Override
    public List<SignalChainStatus> getSignalChainStatus() {
        return signalChainStatusList;
    }

    @Override
    public List<FleetAntennaStatus> getFleetAntennaStatus() {
        return fleetAntennaStatusList;
    }

    @Override
    public List<ChipInfo> getChipStatus() {
        return chipInfoList;
    }

    @Override
    public ADDAInfo getAddaInfo() {
        return addaInfo;
    }

    @Override
    public Map<String, MachineInfo> getMachineInfoMap() {
        return machineInfoMap;
    }

    @Override
    public Map<String, ServiceInfo> getServiceStatus() {
        return serviceInfoMap;
    }

    @Override
    public boolean startService(ServiceInfo serviceInfo) {
        Boolean result = true;
        if (serviceInfo.getAppModular() == AppModular.WEAPON_TASK_MANAGER) {
            configService.startService(weaponTaskManagerPath,weaponTaskManagerJar);
        } else if (serviceInfo.getAppModular() == AppModular.DATA_RESTORE) {
            configService.startService(bganDataRestorePath,bganDataRestoreJar);
        } else {
            JSONObject object = new JSONObject();
            object.put("cmd", HSSoftMonitorCommand.START_SERVICE.getType());
            PayloadType payloadType = getPayloadTypeByAppModular(serviceInfo.getAppModular());
            serviceInfoMap.get(serviceInfo.getAppModular()).setSoftStatusType(HSSoftStatusType.STOP_STATUS);
            result = producerService.publishCommand(KafkaConstants.TOPIC_MONITOR_COMMAND
                    , serviceInfo.getAppModular().getValue(), payloadType, object);
        }

        sysLogService.Add(serviceInfo.getAppModular().getValue(), SysLogLevel.INFO.getLevel(), "start service", "");
        return result;
    }

    @Override
    public boolean stopService(ServiceInfo serviceInfo) {
        Boolean result = true;
        if (serviceInfo.getAppModular() == AppModular.WEAPON_TASK_MANAGER) {
            configService.stopService(weaponTaskManagerPath.concat(weaponTaskManagerJar));
            serviceInfo.setSoftStatusType(HSSoftStatusType.STOP_STATUS);
            serviceInfoMap.put(serviceInfo.getAppModular().getValue(), serviceInfo);
        } else if (serviceInfo.getAppModular() == AppModular.DATA_RESTORE) {
            configService.stopService(bganDataRestorePath.concat(bganDataRestoreJar));
            serviceInfo.setSoftStatusType(HSSoftStatusType.STOP_STATUS);
            serviceInfoMap.put(serviceInfo.getAppModular().getValue(), serviceInfo);
        } else {
            JSONObject object = new JSONObject();
            object.put("cmd", HSSoftMonitorCommand.STOP_SERVICE);
            PayloadType payloadType = getPayloadTypeByAppModular(serviceInfo.getAppModular());
            result = producerService.publishCommand(KafkaConstants.TOPIC_MONITOR_COMMAND
                    , serviceInfo.getAppModular().getValue(), payloadType, object);
        }
        sysLogService.Add(serviceInfo.getAppModular().getValue(), SysLogLevel.INFO.getLevel(), "stop service", "");
        return result;
    }

    @Override
    public boolean restartService(ServiceInfo serviceInfo) {
        Boolean result = true;
        if (serviceInfo.getAppModular() == AppModular.WEAPON_TASK_MANAGER) {
            configService.restartService(weaponTaskManagerPath,weaponTaskManagerJar);
        } else if (serviceInfo.getAppModular() == AppModular.DATA_RESTORE) {
            configService.restartService(bganDataRestorePath,bganDataRestoreJar);
        } else {
            JSONObject object = new JSONObject();
            object.put("cmd", HSSoftMonitorCommand.RESTART_SERVICE);
            PayloadType payloadType = getPayloadTypeByAppModular(serviceInfo.getAppModular());
            result = producerService.publishCommand(KafkaConstants.TOPIC_MONITOR_COMMAND
                    , serviceInfo.getAppModular().getValue(), payloadType, object);
        }
        sysLogService.Add(serviceInfo.getAppModular().getValue(), SysLogLevel.INFO.getLevel(), "restart service", "");
        return result;
    }

    @Override
    public boolean updateServiceStatus(AppModular appModular, JSONObject object) {
        ServiceInfo serviceInfo = new ServiceInfo(appModular);
        if (object.containsKey("status"))
            serviceInfo.setSoftStatusType(HSSoftStatusType.fromInt(object.getInteger("status")));
        if (object.containsKey("startTime")) serviceInfo.setStartTime(object.getString("startTime"));


        ServiceInfo lastServiceInfo = serviceInfoMap.get(serviceInfo.getAppModular().getValue());
        if (serviceInfo.getAppModular() == AppModular.WEAPON_TASK_MANAGER){
            log.info("适配软件上报!:{}",serviceInfo);
            log.info("原适配软件状态信息!:{}",lastServiceInfo);
        }


        if (lastServiceInfo == null) {
            sysLogService.Add(serviceInfo.getAppModular().getValue(), SysLogLevel.INFO.getLevel(), "new service detected", "");
        } else {
            if (!serviceInfo.getSoftStatusType().equals(lastServiceInfo.getSoftStatusType())  // 运行状态发生变化
                    || !serviceInfo.getStartTime().equals(lastServiceInfo.getStartTime())) {   // 启动时间有变化
                sysLogService.Add(serviceInfo.getAppModular().getValue(), SysLogLevel.INFO.getLevel()
                        , "service status changed " + lastServiceInfo.getSoftStatusType() + "--->" + serviceInfo.getSoftStatusType(), "");
            }
        }
        serviceInfoMap.put(serviceInfo.getAppModular().getValue(), serviceInfo);
        return false;
    }

    /**
     * 根据模块类型获取payload type类型
     *
     * @param appModular
     * @return
     */
    private PayloadType getPayloadTypeByAppModular(AppModular appModular) {
        PayloadType payloadType = PayloadType.UNKNOWN;
        switch (appModular) {
            case BGAN_ATTACK:
                payloadType = PayloadType.ATTACK_SOFT_MONITOR_COMMAND;
                break;
            case BGAN_SIGNAL_DECODE:
                payloadType = PayloadType.B_SIGNAL_DECODE_SOFT_MONITOR_COMMAND;
                break;
            case MAINTENANCE:
                payloadType = PayloadType.MAINTENANCE_SOFT_MONITOR_COMMAND;
                break;
            case DATA_RESTORE:
                payloadType = PayloadType.DATA_RESTORE_SOFT_MONITOR_COMMAND;
        }
        return payloadType;
    }

    /**
     * 芯片上报信息
     * @param chipInfoList
     */
    @Override
    public void updateTemperatureAndVoltageStatus(List<ChipInfo> chipInfoList) {
        if (chipInfoList == null || chipInfoList.isEmpty()) {
            log.debug("chipInfoList is empty");
            return;
        }
        this.chipInfoList = chipInfoList;

        ServiceInfo serviceInfo = facilityMap.get(AppModular.CHIP_INFO.getValue());
        serviceInfo.setSoftStatusType(HSSoftStatusType.RUN_STATUS);
        serviceInfo.setUpdateTime(new Date());
        // 下列预警值判断不属于设备故障,可更新状态
        facilityMap.put(AppModular.CHIP_INFO.getValue(),serviceInfo);

        // 获取告警配置
        if (alarmConfig == null) {
            alarmConfig = configService.getAlarmConfig();
        }

        // 芯片文件监测告警
        for (ChipInfo chipInfo : chipInfoList) {
            // 判断上报值是否大于预警值
            Boolean isGt = chipInfo.getTemperature() >= alarmConfig.getTemperature();
            Boolean check = checkIsSaveLog(isGt, "芯片：" + chipInfo.getChipId());
            if (check){
                // 跟新
                StringBuilder message = new StringBuilder();
                message.append("芯片ID：").append(chipInfo.getChipId())
                        .append("，温度值").append(chipInfo.getTemperature()).append("大于设置的告警温度！");

                sysLogService.Add(AppModular.CHIP_INFO.getValue(), SysLogLevel.ERROR.getLevel(), message.toString(), "");
            }
        }
    }

    /**
     * 判断日志保存时间间隔是否超出
     * @param status
     * @param mapKey
     * @return
     */
    public Boolean checkIsSaveLog(Boolean status,String mapKey) {

        Boolean isSaveLog = false;

        // 获取当前上一次上报状态和时间
        StatusAndTime statusAndTime = statusMap.get(mapKey);
        if (Objects.isNull(statusAndTime)) {
            // 初始化
            statusAndTime = new StatusAndTime(false, new Date());
            statusMap.put(mapKey, statusAndTime);
        }

        // 校验时间是否超出日志保存时间间隔
        Boolean isCheckTime = checkStatusTimeExpire(statusAndTime.getTime(), new Date());
        // status==true(代表通过预警值，希望抛出异常)
        if (status) {
            if (!statusAndTime.getIsErr() || isCheckTime) {
                statusMap.put(mapKey, new StatusAndTime(status, new Date()));
                isSaveLog = true;
            }
        } else {
            if (statusAndTime.getIsErr() || isCheckTime) {
                // 可记录正常日志
                statusMap.put(mapKey, new StatusAndTime(status, new Date()));
            }
        }
        return isSaveLog;
    }


    /**
     * 获取空闲CPU
     *
     * @param coreInfoList
     * @return
     */
    private double getAvgCpu(List<CpuCoreInfo> coreInfoList) {
        return coreInfoList.stream().mapToDouble(CpuCoreInfo::getIdleRate).average().orElse(0.0);
    }

    @Override
    public void updateMachineStatus(List<MachineInfo> machineInfoList) {
        // 获取告警配置
        if (alarmConfig == null) {
            alarmConfig = configService.getAlarmConfig();
        }
        ServiceInfo serviceInfo = facilityMap.get(AppModular.BGAN_DC_MANAGEMENT.getValue());
        serviceInfo.setSoftStatusType(HSSoftStatusType.RUN_STATUS);
        serviceInfo.setUpdateTime(new Date());
        // 下列预警值判断不属于设备故障,可更新状态
        facilityMap.put(AppModular.BGAN_DC_MANAGEMENT.getValue(),serviceInfo);

        // 铁疙瘩运行状态监测
        for (MachineInfo machineInfo : machineInfoList) {
            machineInfoMap.put(machineInfo.getName(), machineInfo);

            // 内存使用监测
            Boolean isMemoryGt = machineInfo.getMemInfo().getTotalSize() > 0
                    && machineInfo.getMemInfo().getUsedSize() / machineInfo.getMemInfo().getTotalSize() >= alarmConfig.getMem();
            Boolean check = checkIsSaveLog(isMemoryGt, machineInfo.getName() + "：设备内存");
            if (check){
                StringBuilder message = new StringBuilder();
                message.append("设备").append(machineInfo.getName()).append("，内存使用百分比超出预设告警值")
                        .append(alarmConfig.getMem()).append("!");
                sysLogService.Add(AppModular.BGAN_DC_MANAGEMENT.getValue(), SysLogLevel.ERROR.getLevel()
                        , message.toString(), "");
            }

            // cpu使用监测
            Boolean isCpuGt = 100 - getAvgCpu(machineInfo.getCpuInfoList()) >= alarmConfig.getCpu();
            Boolean cpuCheck = checkIsSaveLog(isCpuGt, machineInfo.getName() + "：设备CPU");
            if (cpuCheck){
                StringBuilder message = new StringBuilder();
                message.append("设备").append(machineInfo.getName()).append("，CPU使用百分比超出预设告警值")
                        .append(alarmConfig.getCpu()).append("!");
                sysLogService.Add(AppModular.BGAN_DC_MANAGEMENT.getValue(), SysLogLevel.ERROR.getLevel()
                        , message.toString(), "");
            }


            // 计算当前设备磁盘总大小
            Integer availableAll = 0;
            for (DiskInfo diskInfo : machineInfo.getDiskInfoList()) {
                availableAll = availableAll + diskInfo.getAvailableSize();
            }
            Boolean isDiskGt = availableAll <= alarmConfig.getDisk();
            Boolean diskCheck = checkIsSaveLog(isDiskGt, machineInfo.getName() + "：设备空间");
            if (diskCheck){
                StringBuilder message = new StringBuilder();
                message.append("设备").append(machineInfo.getName()).append("，可用空间大小，低于预设告警值")
                        .append(alarmConfig.getDisk()).append("!");

                sysLogService.Add(AppModular.BGAN_DC_MANAGEMENT.getValue(), SysLogLevel.ERROR.getLevel()
                        , message.toString(), "");
            }
        }
    }

    @Override
    public void updateSignalChainStatus(List<SignalChainStatus> signalChainStatusList) {
        if (Objects.isNull(signalChainStatusList) || signalChainStatusList.size() == 0) {
            return;
        }
        // 是否需要重新下发（false：否，ture：是）
        Boolean isSend = false;
        ServiceInfo serviceInfo = facilityMap.get(AppModular.SIGNAL_CHAIN.getValue());
        serviceInfo.setUpdateTime(new Date());

        List<PowerAmplifierInfo> chainStatusList = configService.selectPowerAmplifierInfoList();
        // 根据IP分组
        Map<String, SignalChainStatus> signalChainStatusMap = signalChainStatusList.stream().collect(Collectors.toMap(SignalChainStatus::getIp, Function.identity()));
        // 循环当前功放配置信息
        for (PowerAmplifierInfo item : chainStatusList) {
            SignalChainStatus signalChainStatus = signalChainStatusMap.get(item.getIp());
            // 记录日志信息
            StringBuilder stringBuilder = new StringBuilder();
            if (Objects.isNull(signalChainStatus)) {
                // 新增异常记录
                stringBuilder.append("未上报信息！");
                isSend = true;
            } else {
                if (signalChainStatus.getIsConnectSuccess() != 1 || !Objects.equals(signalChainStatus.getPort(), item.getPort())) {
                    stringBuilder.append("连接失败！");
                    isSend = true;
                } else {
                    if (!Objects.equals(signalChainStatus.getGFSJ(), item.getGFSJ())) {
                        stringBuilder.append("设置功放衰减失败！");
                        isSend = true;
                    }
                    if (!Objects.equals(signalChainStatus.getJSSJ(), item.getJSSJ())) {
                        stringBuilder.append("设置接收衰减失败！");
                        isSend = true;
                    }
                }

            }
            Boolean check = checkIsSaveLog(isSend, item.getIp());
            if (check){
                // 超出异常日志时间间隔,可新增异常日志
                sysLogService.Add(AppModular.SIGNAL_CHAIN.getValue(), SysLogLevel.ERROR.getLevel(), "功放IP:" + item.getIp() + stringBuilder, "");
            }
        }

        if (isSend) {
            // 重新下发功放设置
//            configService.sendAmplifierConfigWorkModel(chainStatusList);
            serviceInfo.setSoftStatusType(HSSoftStatusType.STOP_STATUS);
        }else {
            serviceInfo.setSoftStatusType(HSSoftStatusType.RUN_STATUS);
        }
        facilityMap.put(AppModular.SIGNAL_CHAIN.getValue(),serviceInfo);
    }

    @Override
    public void handleAddaInfo(ADDAInfo addaInfo) {
        if (Objects.isNull(addaInfo))return;
        this.addaInfo = addaInfo;
    }

    /**
     * 处理功放状态
     * @param signalChainStatusList
     */
    @Override
    public void handlePowerAmplifier(List<SignalChainStatus> signalChainStatusList) {
        if (Objects.isNull(signalChainStatusList))return;
        // 超出异常日志时间间隔,可新增异常日志
        for (SignalChainStatus item : signalChainStatusList) {
            if (!checkPowerAmplifierTimout(item.getName(),item.getStatusTime()))item.setStatus(1);
            else {
                item.setStatus(0);
                sysLogService.Add(AppModular.SIGNAL_CHAIN.getValue(), SysLogLevel.ERROR.getLevel(), "功放IP:" + item.getIp() + "功放上报状态超时", "");
            }
        }
        this.signalChainStatusList = signalChainStatusList;
        queueSignalChainList.offer(signalChainStatusList);
    }

    /**
     * 处理天线状态
     * @param fleetAntennaStatusList
     */
    @Override
    public void handleFleetAntenna(List<FleetAntennaStatus> fleetAntennaStatusList) {
        if (Objects.isNull(fleetAntennaStatusList))return;
        // 超出异常日志时间间隔,可新增异常日志
        for (FleetAntennaStatus item : fleetAntennaStatusList) {
            if (!checkFleetAntennaTimout(item.getName(),item.getStatusTime()))item.setStatus(1);
            else {
                item.setStatus(0);
                sysLogService.Add(AppModular.SIGNAL_CHAIN.getValue(), SysLogLevel.ERROR.getLevel(), "天线IP:" + item.getIp() + "天线上报状态超时", "");
            }
        }
        this.fleetAntennaStatusList = fleetAntennaStatusList;
        queueFleetAntennaList.offer(fleetAntennaStatusList);
    }

    public Boolean checkPowerAmplifierTimout(String name,String time){
        if (StringUtils.isEmpty(name) || StringUtils.isEmpty(time))return true;
        List<List<SignalChainStatus>> result = queueSignalChainList.getQueue();
        List<SignalChainStatus> list = result.stream().flatMap(List::stream).filter(status -> name.equals(status.getName())).collect(Collectors.toList());
        return list.stream().anyMatch(status -> time.equals(status.getStatusTime()));
    }

    public Boolean checkFleetAntennaTimout(String name,String time){
        if (StringUtils.isEmpty(name) || StringUtils.isEmpty(time))return true;
        List<List<FleetAntennaStatus>> result = queueFleetAntennaList.getQueue();
        List<FleetAntennaStatus> list = result.stream().flatMap(List::stream).filter(status -> name.equals(status.getName())).collect(Collectors.toList());
        return list.stream().anyMatch(status -> time.equals(status.getStatusTime()));
    }

    /**
     * 初始化
     * 获取服务器的运行状态
     */
    public void init() {

        /**
         * 初始化软件、硬件状态
         */
        this.initServiceAndFacility();

        /**
         * 检验服务心跳是否超时
         */
        Executors.newSingleThreadScheduledExecutor().scheduleAtFixedRate(() -> {
            try {
                log.info("检验服务心跳是否超时");
                checkServiceAndFacility();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }, 10, 10, TimeUnit.SECONDS);

        Executors.newSingleThreadScheduledExecutor().scheduleAtFixedRate(() -> {
            try {
                MachineInfo machineInfo = new MachineInfo();
                machineInfo.setName(MACHINE_NAME);
                machineInfo.setMemInfo(getMemoryInfo());
                machineInfo.setDiskInfoList(getDiskInfo());
                machineInfo.setNetworkInfoList(getNetworkInfoList());
                machineInfo.setCpuInfoList(getCpuInfo());
                machineInfoMap.put(machineInfo.getName(), machineInfo);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }, 5, 10, TimeUnit.SECONDS);




    }

    /**
     * 获取内存使用情况
     */
    private MemInfo getMemoryInfo() {
        MemInfo memInfo = new MemInfo();
        OperatingSystemMXBean osmxb = (OperatingSystemMXBean) ManagementFactory.getOperatingSystemMXBean();
        // 总的物理内存
        memInfo.setTotalSize(Math.toIntExact((osmxb.getTotalPhysicalMemorySize()) / 1024));
        // 剩余的物理内存
        memInfo.setAvailableSize(Math.toIntExact(osmxb.getFreePhysicalMemorySize() / 1024));
        // 已使用的物理内存
        memInfo.setUsedSize(Math.toIntExact((osmxb.getTotalPhysicalMemorySize() - osmxb.getFreePhysicalMemorySize()) / 1024));
        return memInfo;
    }

    /**
     * 获取磁盘使用情况
     *
     * @return
     */
    private List<DiskInfo> getDiskInfo() {
        List<DiskInfo> diskInfoList = new ArrayList<>();
        // 磁盘使用情况
        File[] files = File.listRoots();
        for (File file : files) {
            DiskInfo diskInfo = new DiskInfo();
            diskInfo.setDiskPath(file.getPath());
            // 总磁盘
            diskInfo.setDiskSize(Math.toIntExact(file.getTotalSpace() / 1024));
            // 可用空间
            diskInfo.setAvailableSize(Math.toIntExact(file.getFreeSpace() / 1024));
            // 已使用空间
            diskInfo.setUsedSize(diskInfo.getDiskSize() - Math.toIntExact(file.getUsableSpace() / 1024));
            diskInfoList.add(diskInfo);
        }
        return diskInfoList;
    }


    /**
     * 获取网卡信息
     *
     * @return
     */
    private List<NetworkInfo> getNetworkInfoList() {
        List<NetworkInfo> networkInfoList = new ArrayList<>();
        try {
            Enumeration<NetworkInterface> networkInterfaces = NetworkInterface.getNetworkInterfaces();
            for (NetworkInterface item : Collections.list(networkInterfaces)) {
                if (item.getName().contains("vmnet") || item.getName().contains("vnet") || item.isLoopback()
                        || !item.isUp() || !item.supportsMulticast()) {
                    continue;
                }

                NetworkInfo networkInfo = new NetworkInfo();
                // 获取网卡名称
                networkInfo.setName(item.getDisplayName());
                byte[] mac = item.getHardwareAddress();
                if (mac != null) {
                    Formatter formatter = new Formatter();
                    for (byte b : mac) {
                        if (formatter.toString().length() > 0) {
                            formatter.format(":");
                        }
                        formatter.format("%02x", b);
                    }

                    // 获取网卡mac地址
                    networkInfo.setMac(formatter.toString().substring(0, formatter.toString().length() - 1));
                    formatter.close();
                }
                Enumeration<InetAddress> inetAddresses = item.getInetAddresses();
                while (inetAddresses.hasMoreElements()) {
                    InetAddress inetAddress = inetAddresses.nextElement();
                    //获取网卡IP地址
                    if (inetAddress instanceof Inet4Address) {
                        networkInfo.setIp(inetAddress.getHostAddress());
                    }
                }
                networkInfoList.add(networkInfo);
            }
        } catch (SocketException e) {
            throw new RuntimeException(e);
        }
        return networkInfoList;
    }

    /**
     * 获取CPU使用情况
     *
     * @return
     */
    private List<CpuCoreInfo> getCpuInfo() {
        List<CpuCoreInfo> cpuInfoList = new ArrayList<>();
        CpuCoreInfo cpuInfo = new CpuCoreInfo();
        cpuInfoList.add(cpuInfo);
        try {
            SystemInfo systemInfo = new SystemInfo();
            CentralProcessor processor = systemInfo.getHardware().getProcessor();
            long[] prevTicks = processor.getSystemCpuLoadTicks();
            // 睡眠1s
            TimeUnit.SECONDS.sleep(1);
            long[] ticks = processor.getSystemCpuLoadTicks();
            long nice = ticks[TickType.NICE.getIndex()]
                    - prevTicks[TickType.NICE.getIndex()];
            long irq = ticks[TickType.IRQ.getIndex()]
                    - prevTicks[TickType.IRQ.getIndex()];
            long softirq = ticks[TickType.SOFTIRQ.getIndex()]
                    - prevTicks[TickType.SOFTIRQ.getIndex()];
            long steal = ticks[TickType.STEAL.getIndex()]
                    - prevTicks[TickType.STEAL.getIndex()];
            long cSys = ticks[TickType.SYSTEM.getIndex()]
                    - prevTicks[TickType.SYSTEM.getIndex()];
            long user = ticks[TickType.USER.getIndex()]
                    - prevTicks[TickType.USER.getIndex()];
            long iowait = ticks[TickType.IOWAIT.getIndex()]
                    - prevTicks[TickType.IOWAIT.getIndex()];
            long idle = ticks[TickType.IDLE.getIndex()]
                    - prevTicks[TickType.IDLE.getIndex()];
            long totalCpu = user + nice + cSys + idle + iowait + irq + softirq + steal;

            cpuInfo.setIdleRate(idle * 1.0 / totalCpu);
            cpuInfo.setSysRate(cSys * 1.0 / totalCpu);
            cpuInfo.setUserRate(user * 1.0 / totalCpu);
        } catch (Exception e) {
        }
        return cpuInfoList;

    }

    /**
     * 定时查询所有服务的运行情况（判断服务、设备是否超时）
     */
    private void checkServiceAndFacility() {
        Date date = new Date();

        List<ServiceInfo> serviceInfos = new ArrayList<>();
        serviceInfos.addAll(serviceInfoMap.values());
        serviceInfos.addAll(facilityMap.values());

        for (ServiceInfo serviceInfo : serviceInfos) {
            Boolean isTrue = date.after(DateUtils.addMinutes(serviceInfo.getUpdateTime(), 1));

            if (isTrue) {
                serviceInfo.setSoftStatusType(HSSoftStatusType.STOP_STATUS);
                if (serviceInfoMap.containsKey(serviceInfo.getAppModular().getValue())){
                    serviceInfoMap.put(serviceInfo.getAppModular().getValue(), serviceInfo);
                }else {
                    facilityMap.put(serviceInfo.getAppModular().getValue(), serviceInfo);
                }
            }

            Boolean check = checkIsSaveLog(isTrue, serviceInfo.getAppModular().getValue());
            if (check) {
                // 超时报警
                StringBuilder message = new StringBuilder();
                if (serviceInfoMap.containsKey(serviceInfo.getAppModular().getValue())) {
                    message.append("服务模块：").append(serviceInfo.getAppModular().getValue())
                            .append(",service status receive timeout");
                } else {
                    message.append("设备模块：").append(serviceInfo.getAppModular().getValue())
                            .append(",facility status receive timeout");
                }
                sysLogService.Add(serviceInfo.getAppModular().getValue(), SysLogLevel.ERROR.getLevel()
                        , message.toString(), "");
            }
        }
    }

    private void initServiceAndFacility() {
        /**
         * 初始化软件服务运行情况（前端显示）
         */
        serviceInfoMap.put(AppModular.BGAN_ATTACK.getValue(), new ServiceInfo(AppModular.BGAN_ATTACK));
        serviceInfoMap.put(AppModular.BGAN_SIGNAL_DECODE.getValue(), new ServiceInfo(AppModular.BGAN_SIGNAL_DECODE));
        serviceInfoMap.put(AppModular.MAINTENANCE.getValue(), new ServiceInfo(AppModular.MAINTENANCE));
        serviceInfoMap.put(AppModular.DATA_RESTORE.getValue(), new ServiceInfo(AppModular.DATA_RESTORE));
        serviceInfoMap.put(AppModular.WEAPON_TASK_MANAGER.getValue(), new ServiceInfo(AppModular.WEAPON_TASK_MANAGER));

        /**
         * 初始化硬件设备运行情况（前端不显示）
         */
        facilityMap.put(AppModular.CHIP_INFO.getValue(),new ServiceInfo(AppModular.CHIP_INFO));
        facilityMap.put(AppModular.BGAN_DC_MANAGEMENT.getValue(),new ServiceInfo(AppModular.BGAN_DC_MANAGEMENT));
        facilityMap.put(AppModular.SIGNAL_CHAIN.getValue(),new ServiceInfo(AppModular.SIGNAL_CHAIN));
    }

    /***
     * 校验状态记录时间是否期满
     * @param lastTime  上一次上报时间
     * @param time      当前上报时间
     * @return
     */
    private Boolean checkStatusTimeExpire(Date lastTime,Date time){
        Date date = DateUtils.addMinutes(lastTime, 1);
        if (time.after(date)){
            return true;
        }
        return false;
    }

    /**
     * 查询系统状态 1-正常,0-异常
     * @return
     */
    public Integer getHsStatus() {
        List<ServiceInfo> serviceInfos = new ArrayList<>();
        serviceInfos.addAll(facilityMap.values());
        serviceInfos.addAll(serviceInfoMap.values());

        Integer isStatus = 1;
        for (ServiceInfo serviceInfo : serviceInfos) {
            if (serviceInfo.getSoftStatusType() != HSSoftStatusType.RUN_STATUS) {
                isStatus = 0;
                break;
            }
        }
        return isStatus;
    }



}
