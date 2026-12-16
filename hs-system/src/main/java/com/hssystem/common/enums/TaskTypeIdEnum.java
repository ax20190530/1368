package com.hssystem.common.enums;

public enum TaskTypeIdEnum {

    // TODO II
    SMS(6,"短信"),
    TELEPHONE(7,"电话"),
    ONLINE_INTERFERENCE(15,"在线干扰"),
    STANDBY_INTERFERENCE(16,"待机干扰"),


    FORWARD_LOAD_SIGNAL(1,"前向载荷信号"),
    RETURN_LOAD_SIGNAL(2,"反向载荷信号"),
    RETURN_TO_LINK_SIGNAL(3,"反向链路信号"),
    SOFT_SATELLITE_SYSTEM_INITIALIZATION(4,"软卫星系统初始化"),
    REGISTER(5,"注册"),
    INTERNET(8,"上网"),
    POSITION_UPDATE(9,"位置更新"),
    COMMUNICATION_INTERFERENCE(10,"通信干扰"),
    SMS_INTERFERENCE(11,"短信干扰"),
    TELEPHONE_INTERFERENCE(12,"电话干扰"),
    INTERNET_INTERFERENCE(13,"上网干扰"),
    RECONNOITRE(14,"侦察");

//    // TODO I
//    TASK_TYPE_1(1,"用户侦察任务"),
//    TASK_TYPE_2(2,"用户干扰"),
//    TASK_TYPE_3(3,"区域阻断"),
//    TASK_TYPE_4(4,"卫星短信欺骗"),
//    TASK_TYPE_5(5,"卫星话音欺骗"),
//    TASK_TYPE_6(6,"卫星IP通道构建"),
//    TASK_TYPE_7(7,"区域阻止"),
//    TASK_TYPE_8(8,"IMSI诱发"),
//    TASK_TYPE_9(9,"用户通信管控"),
//    TASK_TYPE_10(10,"终端短信欺骗"),
//    TASK_TYPE_11(11,"终端话音欺骗"),
//    TASK_TYPE_12(12,"终端IP通道构建"),
//    TASK_TYPE_13(13,"诱发用户重注册"),
//    TASK_TYPE_14(14,"在线干扰"),
//    TASK_TYPE_15(15,"待机干扰");

    private Integer key;
    private String value;

    TaskTypeIdEnum(Integer key, String value) {
        this.key = key;
        this.value = value;
    }

    public Integer getKey() { return key; }
    public String getValue() { return value;}

    public static String getValue(Integer key) {
        for (TaskTypeIdEnum t : TaskTypeIdEnum.values()) {
            if (t.getKey().equals(key))return t.getValue();
        }
        return null;
    }

}
