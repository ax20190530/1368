package com.hssystem.common.enums;

public enum TaskResultEnum {

    EXECUTE_FAIL(0,"执行失败"),
    EXECUTE_SUCCEED(1,"执行成功");

    private Integer key;
    private String value;

    TaskResultEnum(Integer key, String value) {
        this.key = key;
        this.value = value;
    }

    public Integer getKey() { return key; }
    public String getValue() { return value;}

    public static String getValue(Integer key) {
        for (TaskResultEnum t : TaskResultEnum.values()) {
            if (t.getKey().equals(key))return t.getValue();
        }
        return null;
    }

}
