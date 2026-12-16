package com.hssystem.common.enums;

public enum SimulatTaskTypeEnum {

    REGISTER(5,1),
    SMS(6,2),
    TELEPHONE(7,3),
    INTERNET(8,4);

    private Integer key;
    private Integer value;

    SimulatTaskTypeEnum(Integer key, Integer value) {
        this.key = key;
        this.value = value;
    }

    public Integer getKey() { return key; }
    public Integer getValue() { return value;}

    public static Integer getValue(Integer key) {
        for (SimulatTaskTypeEnum t : SimulatTaskTypeEnum.values()) {
            if (t.getKey().equals(key))return t.getValue();
        }
        return null;
    }

}
