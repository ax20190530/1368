package com.hssystem.common.kafka.model;

import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.util.List;

@ApiModel(value="MachineInfo对象", description="机器信息")
@Data
public class MachineInfo {
    /**
     * 设备名称
     */
    private String name;

    /**
     * 设备CPU信息
     */
    private List<CpuCoreInfo> cpuInfoList;

    /**
     * 磁盘信息
     */
    private List<DiskInfo> diskInfoList;

    /**
     * 内存信息
     */
    private MemInfo memInfo;

    /**
     * 网卡信息
     */
    private List<NetworkInfo> networkInfoList;

    /**
     * 芯片信息
     */
    private List<ChipInfo> chipInfoList;

    /**
     * 总电压
     */
    private double TotalVoltage;
}
