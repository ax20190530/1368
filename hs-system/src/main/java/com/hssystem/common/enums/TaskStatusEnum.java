package com.hssystem.common.enums;

public enum TaskStatusEnum {

    // TODO I型
//    TASK_STATUS_0(0,"下发待确认"),
//    TASK_STATUS_1(1,"待装填"),
//    TASK_STATUS_2(2,"待执行"),
//    TASK_STATUS_3(3,"已锁定"),
//    TASK_STATUS_4(4,"开始执行中"),
//    TASK_STATUS_5(5,"执行中"),
//    TASK_STATUS_6(6,"终止执行中"),
//    TASK_STATUS_7(7,"已取消"),
//    TASK_STATUS_8(8,"执行完成"),

    // TODO III型
    ISSUE_WAIT_AFFIRM(0,"下发待确认"),
    WAIT_FILLING(1,"待装填"),
    WAIT_EXECUTE(2,"待执行"),
    MAY_EXECUTE(3,"已锁定"),
    START_EXECUTE_IN(4,"开始执行中"),
    START_EXECUTE(5,"执行中"),
    SUSPEND_EXECUTE_IN(6,"终止执行中"),
    EXECUTE_SUCCEED(7,"执行完成"),
    EXECUTE_FAIL(8,"执行完成"),
    CALL_OFF(9,"已取消"),
    SUSPEND_EXECUTE(10,"执行完成");

    private Integer key;
    private String value;

    TaskStatusEnum(Integer key, String value) {
        this.key = key;
        this.value = value;
    }

    public Integer getKey() { return key; }
    public String getValue() { return value;}

    public static String getValue(Integer key) {
        for (TaskStatusEnum t : TaskStatusEnum.values()) {
            if (t.getKey().equals(key))return t.getValue();
        }
        return null;
    }

}
