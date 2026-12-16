package com.hssystem.common.constant;

/**
 * 通用常量信息
 *
 */
public class TaskConstants {

    public static final Integer TASK_TYPE_ID_1 = 1;

    public static final Integer TASK_TYPE_ID_2 = 2;

    public static final Integer TASK_TYPE_ID_3 = 3;

    public static final Integer TASK_TYPE_ID_4 = 4;

    public static final Integer TASK_TYPE_ID_5 = 5;

    public static final Integer TASK_TYPE_ID_6 = 6;

    public static final Integer TASK_TYPE_ID_7 = 7;

    public static final Integer TASK_TYPE_ID_8 = 8;

    public static final Integer TASK_TYPE_ID_9 = 9;

    public static final Integer TASK_TYPE_ID_10 = 10;

    public static final Integer TASK_TYPE_ID_11 = 11;

    public static final Integer TASK_TYPE_ID_12 = 12;

    public static final Integer TASK_TYPE_ID_13 = 13;

    public static final Integer TASK_TYPE_ID_14 = 14;
    public static final Integer TASK_TYPE_ID_15 = 15;
    public static final Integer TASK_TYPE_ID_16 = 16;

    public static final Integer DELETE_FLAG = 1;

    public static final Integer TASK_SUCCESS = 1;

    public static final Integer TASK_STATUS_WAIT = 0;

    public static final Integer TASK_STATUS_RUN = 1;

    public static final Integer TASK_STATUS_STOP_SUCCESS = 2;

    public static final Integer TASK_STATUS_STOP_ERROR = 3;

    public static final Integer TASK_STATUS_STOP_BY_STOP_COMMAND = 4;

    public static final Integer TASK_STATUS_STOP_BY_TASK_STOP = 5;

    public static final Integer EXECUTE_FAIL = 0;
    public static final Integer EXECUTE_SUCCEED = 1;


    // 调试模式载荷类型数据发射状态
    public static final Integer Task_Stop_Status = 0;//未执行， 停止

    public static final Integer Task_Running_Status = 1;// 执行中

    /**
     * 评估超时时间（单位：秒）
     * Ⅰ型评估5min之内的信令 存在就可以执行
     */
    public static final Long TASK_TIMEOUT_NUM = 300000L;

    public static final Integer TASK_STATUS_LIST = 0x200;//发送task状态至前端

    public static final Integer TASK_REC_STATUS_LIST = 0x208;//发送recTask状态至前端

    public static final Integer BACKUPS_TASK_STATUS = 0x209;//发送数据备份状态至前端

    public static final Integer SPOT_BEAM_CONTROL_TYPE = 0x210;//发送自动控守信息至前端

    public static final Integer CHANNEL_STATUS = 0x211;//发送通道状态给前端

    public static final Integer SYS_STATUS = 0x212;//发送系统状态

    public static final Integer TX_SIGNAL_DATA = 0x201;//发送TX_SIGNAL_DATA至前端
    /**
     * 有存在板内task不匹配情况，前端需要主动查询一遍
     */
    public static final Integer TASK_STATUS_CHANGE = 0x204;

}
