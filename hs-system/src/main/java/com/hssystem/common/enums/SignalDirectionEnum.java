package com.hssystem.common.enums;

public enum SignalDirectionEnum {

    FWD(0,"前向"),
    RET(1,"反向"),
    UNKNOWN(2,"未知");

    private Integer key;
    private String value;

    SignalDirectionEnum(Integer key, String value) {
        this.key = key;
        this.value = value;
    }

    public Integer getKey() { return key; }
    public String getValue() { return value;}

    public static String getValue(Integer key) {
        for (SignalDirectionEnum t : SignalDirectionEnum.values()) {
            if (t.getKey().equals(key))return t.getValue();
        }
        return null;
    }

}
