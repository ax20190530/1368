package com.hssystem.common.constant;

public class RedisConstants {

    /**
     * 24小时主动清空
     */
    public static final Integer CLEAR_TIME = 24;

    public static final String REDIS_ASTERISK = "*";

    public static final String REDIS_COLON = ":";

    public static final String REDIS_BEAR_TYPE_LIST = "BEAR_TYPE_LIST";

    public static final String REDIS_TASK_TYPE_LIST = "TASK_TYPE_LIST";

    public static final String REDIS_UE_CLASS_LIST = "UE_CLASS_LIST";

    public static final String REDIS_SIGNAL_TYPE_LIST = "SIGNAL_TYPE_LIST";

    public static final String SATELLITE_INFO_LIST = "SATELLITE_INFO_LIST";

    public static final String ATTACK_RUNNER_STATUS_LIST = "ATTACK_RUNNER_STATUS_LIST";

    public static final String TASK_STATUS_LIST = "TASK_STATUS_LIST";

    public static final String TASK_EXECUTE_LIST = "TASK_EXECUTE_LIST";

    public static final String TASK_REC_EXECUTE_LIST = "TASK_REC_EXECUTE_LIST";

    public static final String TASK_REC_RUN_LIST = "TASK_REC_RUN_LIST";

    public static final String SPOT_BEAM_CONF_SOURCE_LIST = "SPOT_BEAM_CONF_SOURCE_LIST";

    public static final String REDIS_SIGNAL_DATA_LIST = "SIGNAL_DATA_LIST";

    public static final String TASK_PROCESS_EVAL = "TASK_PROCESS_EVAL";

    public static final Integer REDIS_SIGNAL_DATA_LIST_DURATION = 5;

    public static final String REDIS_TARGET_SIGNAL_DATA_LIST = "TARGET_SIGNAL_DATA_LIST";

    public static final String REDIS_ADSORB_USER_DATA_LIST = "ADSORB_USER_DATA_LIST";

    /**
     * 系统信令Redis Key
     */
    public static final String REDIS_SYSTEM_SIGNAL_LIST = "SYSTEM_SIGNAL_LIST";

    public static final Integer REDIS_TARGET_SIGNAL_DATA_LIST_DURATION = 10;

    public static final String REDIS_MESSAGE_DATA_LIST = "MESSAGE_DATA_LIST";

    public static final Integer REDIS_MESSAGE_DATA_LIST_DURATION = 30;

    public static final String REDIS_DEVICE_LOCATION = "DEVICE_LOCATION";

    public static final String REDIS_SPOT_BEAM_CONF = "SPOT_BEAM_CONF";

    public static final String REDIS_SPOT_BEAM_INFO_LIST = "SPOT_BEAM_INFO_LIST";

    public static final String REDIS_SATELLITE_LIST = "SATELLITE_LIST";

    /**
     * 行动模式状态
     */
    public static final String REDIS_KAFKA_ATTACK_STATUS = "KAFKA_ATTACK_STATUS";

    /**
     * 行动模式超时时间(s)
     */
    public static final Integer REDIS_KAFKA_ATTACK_STATUS_TIMEOUT = 30;

    // 训练模式：0-否，1-是
    public static final String TRAINING_MODE = "TRAINING_MODE";

    // 波束控制模式：0-手动，1-自动
    public static final String SPOT_BEAM_CONTROL_MODE = "SPOT_BEAM_CONTROL_MODE";

    // 自动控守默认关闭
    public static final String DEFAULT_SPOT_BEAM_CONTROL_MODE = "0";

    // 自动控守默认关闭
    public static final String SPOT_BEAM_CONTROL_MODE_0 = "0";

    public static final String SPOT_BEAM_CONTROL_MODE_1 = "1";

    // 训练模式默认关闭
    public static final String DEFAULT_TRAINING_MODE = "0";
    // 数据备份
    public static final String BACKUP_TASK_SCHEDULED = "BACKUP_TASK_SCHEDULED";
    // 发送系统状态间隔时间
    public static final String SEND_HS_SYSTEM_STATUS_TIME = "SEND_HS_SYSTEM_STATUS_TIME";

    // 默认发送系统状态间隔时间
    public static final Integer DEFAULT_SEND_HS_SYSTEM_STATUS_TIME = 10;

    // imei设备用户信息
    public static final String IMEI_USER_INFO = "IMEI_USER_INFO";
    // imsi用户信息
    public static final String IMSI_USER_INFO = "IMSI_USER_INFO";
    // 上报控守通道信息
    public static final String COMMAND_CHANNEL_INFO = "COMMAND_CHANNEL_INFO";


}
