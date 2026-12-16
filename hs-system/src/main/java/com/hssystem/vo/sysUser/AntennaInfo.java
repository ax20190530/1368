package com.hssystem.vo.sysUser;

import lombok.Data;

@Data
public class AntennaInfo {

    private String deviceName;
    private Integer deviceType;
    private String ipAddr;
    private Integer ipPort;
    private Double longitude;
    private Integer beaconFrequency;

}
