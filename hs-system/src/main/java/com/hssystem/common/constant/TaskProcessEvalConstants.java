package com.hssystem.common.constant;

/**
 * 通用常量信息
 *
 */
public class TaskProcessEvalConstants {

    public static final String IMSI = "IMSI";

    public static final String STATUS = "status";

    public static final String TASK_ID = "taskId";

    /**
     * 干扰
     */
    public static final Integer INTERFERENCE_TYPE = 23;
    /**
     * 侦察
     */
    public static final Integer SPYON_TYPE = 25;
    /**
     * 短信发送判断是否成功条件
     */
    public static final Integer SMS_SUCCESS_TYPE = 11;
    /**
     * 电话判断是否成功条件
     */
    public static final Integer PHONE_SUCCESS_TYPE = 15;
    /**
     * 上网判断是否成功条件
     */
    public static final Integer IP_SUCCESS_TYPE = 20;
    /**
     * 注册判断是否成功条件
     */
    public static final Integer REGISTER_SUCCESS_TYPE = 8;
    /**
     * 执行成功
     */
    public static final Integer TASK_STATUS_SUCCESS = 7;
    /**
     * 执行失败
     */
    public static final Integer TASK_STATUS_ERROR = 8;

    public static final Boolean SUCCESS = true;

    public static final Boolean ERROR = false;

}
