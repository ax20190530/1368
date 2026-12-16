package com.hssystem.common.constant;

/**
 * 通用Sql常量信息
 *
 */
public class SqlConstants {

    public static final String LIMIT_ = "LIMIT ";
    public static final String LIMIT_1 = "LIMIT 1";

    public static final Integer BASE_MAPPER_SUCCESS_CODE = 1;


    //bgan库
    public static final String AUDIO_TABLE_NAME = "audio";
    public static final String G3_FAX_TABLE_NAME = "g3_fax";
    public static final String IP_TABLE_NAME = "ip";
    public static final String RDI_ISDN_TABLE_NAME = "rdi_isdn";
    public static final String SIGNAL_DATA_TABLE_NAME = "signal_data";
    public static final String SMS_TABLE_NAME = "sms";
    public static final String SPEECH_TABLE_NAME = "speech";
    public static final String UDI_ISDN_TABLE_NAME = "udi_isdn";
    public static final String UNKNOW_TABLE_NAME = "unknow";

    //bgan_attack库
    public static final String ATTACK_RUNNER_TABLE_NAME = "attack_runner";
    public static final String TASK_TABLE_NAME = "task";
    public static final String ATTACK_SIGNAL_DATA_TABLE_NAME = "attack_signal_data";
    public static final String TX_SIGNAL_DATA_TABLE_NAME = "tx_signal_data";


    //sys_user库
    public static final String OPERATOR_LOG_TABLE_NAME = "operator_log";
    public static final String SYS_LOG_TABLE_NAME = "sys_log";
    public static final String WINDOWS_FILE_LOCATION = "D:\\data\\sql";
    public static final String LINUX_FILE_LOCATION = "/home/kylin/data/sql";

    public static final Integer SQL_DATA_PAGE_SIZE = 5000;

}
