package com.hssystem.common.enums;

public enum SatelliteSimulateTaskTypeEnum {

    // TODO I 业务问题
//    SMS(4,1),
//    TELEPHONE(5,2),
//    ONLINE_INTERFERENCE(6,6),
//    STANDBY_INTERFERENCE(7,7),
//    IMSI_INTERFERENCE(8,8),
//    USER_INTERFERENCE(9,9);

    // TODO  II 业务问题
    SMS(6,1),
    TELEPHONE(7,2),
    ONLINE_INTERFERENCE(15,6),
    STANDBY_INTERFERENCE(16,7);

    private Integer key;
    private Integer value;

    SatelliteSimulateTaskTypeEnum(Integer key, Integer value) {
        this.key = key;
        this.value = value;
    }

    public Integer getKey() { return key; }
    public Integer getValue() { return value;}

    public static Integer getValue(Integer key) {
        for (SatelliteSimulateTaskTypeEnum t : SatelliteSimulateTaskTypeEnum.values()) {
            if (t.getKey().equals(key))return t.getValue();
        }
        return null;
    }

}
