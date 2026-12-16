package com.hssystem.common.task;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.hssystem.common.enums.AppModular;
import com.hssystem.common.enums.HSSoftStatusType;
import com.hssystem.common.kafka.model.ADDAInfo;
import com.hssystem.common.kafka.model.ChipInfo;
import com.hssystem.common.kafka.model.CpuCoreInfo;
import com.hssystem.common.kafka.model.DiskInfo;
import com.hssystem.common.kafka.model.MachineInfo;
import com.hssystem.common.kafka.model.MemInfo;
import com.hssystem.common.kafka.model.NetworkInfo;
import com.hssystem.common.ws.FftWebSocketEndpoint;
import com.hssystem.mapper.sysUser.RoleMapper;
import com.hssystem.mapper.sysUser.UserMapper;
import com.hssystem.mapper.sysUser.UserRoleMapper;
import com.hssystem.model.sysUser.Role;
import com.hssystem.model.sysUser.User;
import com.hssystem.model.sysUser.UserRole;
import com.hssystem.model.system.FleetAntennaStatus;
import com.hssystem.model.system.SignalChainStatus;
import com.hssystem.service.system.SystemMonitorService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

import javax.annotation.PreDestroy;
import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Random;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * 运控运维模块模拟数据任务：设备管理（系统监控）、系统管理（用户/角色）、频谱分析（FFT 推送）。
 * <p>
 * 不修改任何既有业务逻辑，只在真实硬件上报缺失时，通过 {@link SystemMonitorService} 已有的上报入口
 * 填充芯片 / ADDA / 功放 / 天线 / 设备（D2000）/ 服务运行状态；用户与角色表不足时补造模拟数据。
 * <p>
 * 开关：application.yml 中 hssystem.mock.enabled = true（同时控制 /FFT 频谱推送）
 */
@Component
@Slf4j
public class MockMaintenanceTask implements ApplicationListener<ApplicationReadyEvent> {

    /**
     * 造数开关
     */
    @Value("${hssystem.mock.enabled:false}")
    private boolean mockEnabled;

    @Resource
    private SystemMonitorService systemMonitorService;

    @Resource
    private UserMapper userMapper;

    @Resource
    private RoleMapper roleMapper;

    @Resource
    private UserRoleMapper userRoleMapper;

    /**
     * 状态刷新间隔（秒），与前端监控页 5 秒轮询保持一致
     */
    private static final int MONITOR_PERIOD_SECONDS = 5;

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * 模拟的功放（信号链路）
     */
    private static final String[][] POWER_AMPLIFIERS = {
            {"功放A", "192.168.1.71", "8000"},
            {"功放B", "192.168.1.72", "8001"}
    };

    /**
     * 模拟的天线
     */
    private static final String[][] FLEET_ANTENNAS = {
            {"天线A", "192.168.1.81", "6000"},
            {"天线B", "192.168.1.82", "6001"}
    };

    /**
     * 模拟用户：账号 / 用户名 / 备注 / 所属角色名
     */
    private static final String[][] MOCK_USERS = {
            {"operator1", "张运维", "运维操作员，负责设备巡检与通道配置", "操作员"},
            {"operator2", "李监控", "运维操作员，负责系统状态监控", "操作员"},
            {"analyst1", "王分析", "频谱分析员，负责信号频谱研判", "观察员"},
            {"analyst2", "赵分析", "频谱分析员，负责频谱数据记录", "观察员"}
    };

    private ScheduledExecutorService scheduler;

    private final Random random = new Random();

    /**
     * 服务启动时间，用于前端展示运行时长
     */
    private final String serviceStartTime = LocalDateTime.now().minusHours(3).withNano(0).format(TIME_FORMAT);

    @Override
    public void onApplicationEvent(ApplicationReadyEvent event) {
        if (!mockEnabled) {
            log.info("运控运维模拟数据任务未开启（hssystem.mock.enabled=false）");
            return;
        }
        // 频谱分析 /FFT 端点同样由该开关控制
        FftWebSocketEndpoint.setMockEnabled(true);
        safeMockUsers();
        scheduler = Executors.newScheduledThreadPool(1);
        scheduler.scheduleAtFixedRate(this::safeMockMonitor, 1, MONITOR_PERIOD_SECONDS, TimeUnit.SECONDS);
        log.info("运控运维模拟数据任务已启动：设备监控/芯片/ADDA/功放/天线/服务状态 {}s 刷新，/FFT 频谱每秒推送",
                MONITOR_PERIOD_SECONDS);
    }

    @PreDestroy
    public void stop() {
        if (scheduler == null) return;
        scheduler.shutdownNow();
        log.info("运控运维模拟数据任务已停止");
    }

    /* ---------------- 设备管理（系统监控） ---------------- */

    private void safeMockMonitor() {
        try {
            mockMonitor();
        } catch (Exception e) {
            log.error("模拟设备监控数据异常", e);
        }
    }

    private void mockMonitor() {
        String statusTime = LocalDateTime.now().withNano(0).format(TIME_FORMAT);
        // 芯片温度电压
        systemMonitorService.updateTemperatureAndVoltageStatus(buildChipStatus());
        // 卫星信号 / 终端信号 AD/DA
        systemMonitorService.handleAddaInfo(buildAddaInfo());
        // 功放（信号链路）
        systemMonitorService.handlePowerAmplifier(buildSignalChainStatus(statusTime));
        // 天线
        systemMonitorService.handleFleetAntenna(buildFleetAntennaStatus(statusTime));
        // 收发设备（前端取 D2000Info 展示 CPU / 内存 / 磁盘 / 网口）
        systemMonitorService.updateMachineStatus(Collections.singletonList(buildD2000Info()));
        // 软件模块运行状态
        mockServiceStatus();
    }

    private List<ChipInfo> buildChipStatus() {
        List<ChipInfo> list = new ArrayList<>();
        list.add(buildChip("D2000", 41.5, 1.05));
        list.add(buildChip("VU13P", 46.2, 0.92));
        list.add(buildChip("7045", 39.8, 1.18));
        return list;
    }

    private ChipInfo buildChip(String chipId, double temperature, double voltage) {
        ChipInfo chip = new ChipInfo();
        chip.setChipId(chipId);
        // 温度保持在告警阈值(70℃)以下，电压做小幅波动
        chip.setTemperature(round2(temperature + random.nextDouble() * 4 - 2));
        chip.setVoltage(round2(voltage + random.nextDouble() * 0.04 - 0.02));
        return chip;
    }

    private ADDAInfo buildAddaInfo() {
        ADDAInfo addaInfo = new ADDAInfo();
        addaInfo.setAd0da0Status(1);
        addaInfo.setAd1da1Status(1);
        return addaInfo;
    }

    private List<SignalChainStatus> buildSignalChainStatus(String statusTime) {
        List<SignalChainStatus> list = new ArrayList<>();
        for (String[] item : POWER_AMPLIFIERS) {
            SignalChainStatus status = new SignalChainStatus();
            status.setName(item[0]);
            status.setIp(item[1]);
            status.setPort(Integer.parseInt(item[2]));
            status.setIsConnectSuccess(1);
            status.setIsLowVoltage(0);
            status.setIsOverHeat(0);
            status.setIsOverVoltage(0);
            status.setHavePower(1);
            status.setTR(1);
            status.setGFSJ(round2(20 + random.nextDouble()));
            status.setJSSJ(20);
            status.setTemperature(30 + random.nextInt(15));
            status.setStatusTime(statusTime);
            list.add(status);
        }
        return list;
    }

    private List<FleetAntennaStatus> buildFleetAntennaStatus(String statusTime) {
        List<FleetAntennaStatus> list = new ArrayList<>();
        double longitude = 121.4737;
        for (String[] item : FLEET_ANTENNAS) {
            FleetAntennaStatus status = new FleetAntennaStatus();
            status.setName(item[0]);
            status.setIp(item[1]);
            status.setPort(Integer.parseInt(item[2]));
            status.setIsConnectSuccess(1);
            status.setRunStatus(1);
            status.setBeaconFrequency(1545000);
            status.setLongitude(round4(longitude + random.nextDouble() * 0.05));
            status.setStatusTime(statusTime);
            longitude += 0.1;
            list.add(status);
        }
        return list;
    }

    /**
     * 收发设备主机（前端按 D2000Info 取用），单位均为 KB
     */
    private MachineInfo buildD2000Info() {
        MachineInfo machineInfo = new MachineInfo();
        machineInfo.setName("D2000Info");

        List<CpuCoreInfo> cpuInfoList = new ArrayList<>();
        for (int i = 0; i < 8; i++) {
            CpuCoreInfo cpuInfo = new CpuCoreInfo();
            double idle = round4(0.62 + random.nextDouble() * 0.28);
            cpuInfo.setIdleRate(idle);
            cpuInfo.setSysRate(round4((1 - idle) * 0.4));
            cpuInfo.setUserRate(round4((1 - idle) * 0.55));
            cpuInfo.setWaitRate(round4((1 - idle) * 0.05));
            cpuInfoList.add(cpuInfo);
        }
        machineInfo.setCpuInfoList(cpuInfoList);

        MemInfo memInfo = new MemInfo();
        int total = 8 * 1024 * 1024;
        int available = (int) (total * (0.35 + random.nextDouble() * 0.2));
        memInfo.setTotalSize(total);
        memInfo.setAvailableSize(available);
        memInfo.setUsedSize(total - available);
        machineInfo.setMemInfo(memInfo);

        List<DiskInfo> diskInfoList = new ArrayList<>();
        diskInfoList.add(buildDisk("/data", 512L * 1024 * 1024, 0.42));
        diskInfoList.add(buildDisk("/home", 256L * 1024 * 1024, 0.65));
        machineInfo.setDiskInfoList(diskInfoList);

        List<NetworkInfo> networkInfoList = new ArrayList<>();
        networkInfoList.add(buildNetwork("eth0", "192.168.1.70", "b4:96:91:32:1a:01"));
        networkInfoList.add(buildNetwork("eth1", "192.168.1.79", "b4:96:91:32:1a:02"));
        machineInfo.setNetworkInfoList(networkInfoList);

        machineInfo.setChipInfoList(buildChipStatus());
        machineInfo.setTotalVoltage(3.3);
        return machineInfo;
    }

    private DiskInfo buildDisk(String path, long totalKb, double usedRatio) {
        DiskInfo diskInfo = new DiskInfo();
        diskInfo.setDiskPath(path);
        diskInfo.setDiskSize((int) totalKb);
        diskInfo.setAvailableSize((int) (totalKb * (1 - usedRatio)));
        diskInfo.setUsedSize((int) (totalKb * usedRatio));
        return diskInfo;
    }

    private NetworkInfo buildNetwork(String name, String ip, String mac) {
        NetworkInfo networkInfo = new NetworkInfo();
        networkInfo.setName(name);
        networkInfo.setIp(ip);
        networkInfo.setMac(mac);
        networkInfo.setNetmask("255.255.255.0");
        networkInfo.setRxBytes((long) (1024 * 1024 * (100 + random.nextInt(900))));
        networkInfo.setTxBytes((long) (1024 * 1024 * (50 + random.nextInt(400))));
        networkInfo.setRxRate(round2(1024 * (200 + random.nextInt(1800))));
        networkInfo.setTxRate(round2(1024 * (100 + random.nextInt(900))));
        return networkInfo;
    }

    /**
     * 软件模块运行状态：全部置为运行中，并给出启动时间用于展示运行时长
     */
    private void mockServiceStatus() {
        for (AppModular appModular : Arrays.asList(AppModular.BGAN_ATTACK, AppModular.BGAN_SIGNAL_DECODE,
                AppModular.MAINTENANCE, AppModular.DATA_RESTORE, AppModular.WEAPON_TASK_MANAGER)) {
            JSONObject object = new JSONObject();
            object.put("status", HSSoftStatusType.RUN_STATUS.getType());
            object.put("startTime", serviceStartTime);
            systemMonitorService.updateServiceStatus(appModular, object);
        }
    }

    /* ---------------- 系统管理（用户 / 角色） ---------------- */

    private void safeMockUsers() {
        try {
            mockUsers();
        } catch (Exception e) {
            log.error("模拟用户角色数据异常", e);
        }
    }

    /**
     * 用户表只有内置管理员时，补造若干运维/分析账号（复用 admin 的密码哈希），并绑定角色
     */
    private void mockUsers() {
        User admin = userMapper.selectOne(new QueryWrapper<User>().eq("account", "admin").last("limit 1"));
        if (admin == null || admin.getPassword() == null) {
            log.warn("未找到内置管理员账号，跳过模拟用户生成");
            return;
        }
        ensureRole("操作员", "日常运维操作，可配置通道与设备");
        ensureRole("观察员", "只读查看运控运维各模块数据");

        Date now = new Date();
        for (int i = 0; i < MOCK_USERS.length; i++) {
            String account = MOCK_USERS[i][0];
            Long exists = userMapper.selectCount(new QueryWrapper<User>().eq("account", account));
            if (exists != null && exists > 0) continue;

            User user = new User();
            user.setAccount(account);
            user.setUserName(MOCK_USERS[i][1]);
            user.setPassword(admin.getPassword());
            user.setStatus(0);
            user.setDetails(MOCK_USERS[i][2]);
            user.setLastLogin(new Date(now.getTime() - (i + 1) * 3600000L));
            user.setCreateTime(new Date(now.getTime() - (i + 1) * 86400000L * 7));
            user.setUpdateTime(new Date(now.getTime() - (i + 1) * 86400000L));
            userMapper.insert(user);

            Role role = roleMapper.selectOne(new QueryWrapper<Role>()
                    .eq("name", MOCK_USERS[i][3]).last("limit 1"));
            if (role != null) {
                bindUserRole(user.getId(), role.getId());
            }
            log.info("已生成模拟用户：{}", account);
        }
    }

    private void ensureRole(String name, String details) {
        Long exists = roleMapper.selectCount(new QueryWrapper<Role>().eq("name", name));
        if (exists != null && exists > 0) return;
        Role role = new Role();
        role.setName(name);
        role.setDetails(details);
        role.setStatus(0);
        role.setCreateTime(new Date());
        roleMapper.insert(role);
        log.info("已生成模拟角色：{}", name);
    }

    private void bindUserRole(Long userId, Long roleId) {
        if (userId == null || roleId == null) return;
        Long exists = userRoleMapper.selectCount(new QueryWrapper<UserRole>()
                .eq("user_id", userId).eq("role_id", roleId));
        if (exists != null && exists > 0) return;
        UserRole userRole = new UserRole();
        userRole.setUserId(userId);
        userRole.setRoleId(roleId);
        userRole.setCreateTime(new Date());
        userRoleMapper.insert(userRole);
    }

    /* ---------------- 工具方法 ---------------- */

    private double round2(double value) {
        return Math.round(value * 100D) / 100D;
    }

    private double round4(double value) {
        return Math.round(value * 10000D) / 10000D;
    }
}
