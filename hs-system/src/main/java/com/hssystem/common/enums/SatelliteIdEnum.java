package com.hssystem.common.enums;

import java.util.Objects;

public enum SatelliteIdEnum {

    MIDDLE_EAST(3,50319,"Middle-East (6-F1)"),
    ASIA_PACIFIC(5,28899,"Asia-Pacific (4-F2)"),
    EUROPE_AFRICA(6,39215,"Europe-Africa (4A-F4)"),
    AMERICA(7,50319,"America (4-F3)"),
    ASIA_PACIFIC_8(8,5,"Asia-Pacific");

    private Integer key;
    private Integer noradId;
    private String value;

    SatelliteIdEnum(Integer key,Integer noradId, String value) {
        this.key = key;
        this.noradId = noradId;
        this.value = value;
    }

    public Integer getKey() { return key; }
    public Integer getNoradId() { return noradId; }
    public String getValue() { return value;}

    public static SatelliteIdEnum get(Integer key) {
        for (SatelliteIdEnum t : SatelliteIdEnum.values()) {
            if (t.getKey().equals(key))return t;
        }
        return null;
    }

    public static String getValue(Integer key) {
        SatelliteIdEnum satelliteIdEnum = get(key);
        if (Objects.isNull(satelliteIdEnum))return null;
        return satelliteIdEnum.getValue();
    }

    public static Integer getNoradId(Integer key) {
        SatelliteIdEnum satelliteIdEnum = get(key);
        if (Objects.isNull(satelliteIdEnum))return null;
        return satelliteIdEnum.getNoradId();
    }

}
