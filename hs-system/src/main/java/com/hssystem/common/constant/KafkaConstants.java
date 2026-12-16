package com.hssystem.common.constant;

/**
 * 通用常量信息
 *
 */
public class KafkaConstants {

    public static final Long DEFAULT_LONG_VALUE = 0L;

    public static final String SIGNAL_GROUP = "BgConsumerSignalGroup1368";

    public static final String COMMON_GROUP = "BgConsumerCommonGroup1368";

    public static final String CHANNEL_GROUP = "BgChannelGroup1368";


    public static final Integer DEFAULT_INTEGER_VALUE = 0;

    public static final Integer DEFAULT_GAIN_VALUE = 10;

    public static final Integer DEFAULT_BEARTYPE_VALUE = 12;

    public static final Integer DEFAULT_PRIORITY_VALUE = 3;

    public static final String TOPIC_COMMAND = "Command";

    public static final String TOPIC_MAINTENANCE = "Maintenance";


    public static final String TOPIC_HS_STATUS = "HSStatus";

    public static final String TOPIC_MONITOR_COMMAND = "MonitorCommand";

    public static final String TOPIC_BGANSIGNAL = "BGANSignal";

    public static final String TOPIC_ATTACK = "Attack";

    public static final String FPGA_CHANNEL_STATUS_KEY = "FPGAChannalStatus";

    public static final String UTC_DATE = "UTCDate";

    public static final String FPGA_COMMAND_KEY = "FPGACommand";

    public static final String BROADCAST_KEY = "Broadcast";

    public static final String POSITION_KEY = "Position";

    public static final String SIGNAL_KEY = "Signal";

    public static final String USER_DATA_KEY = "UserData";

    public static final String BGAN_SIGNAL_CONFIG_STATUS_KEY = "BGANSignalConfigStatus";

    // 服务控制下发命令相关Key
    public static final String MONITOR_BGAN_SIGNAL_DECODE_SOFT_COMMAND_KEY = "BganSignalDecode";
    public static final String MONITOR_MAINTENANCE_SOFT_COMMAND_KEY = "Maintenance";
    public static final String MONITOR_ATTACK_SOFT_COMMAND_KEY = "Attack";

    public static final String PAYLOAD_TYPE = "payloadType";

    // 设备状态相关常量
    /**
     * 硬件状态信息
     */
    public static final String HS_HARDWARE_STATUS_KEY = "HSHardwareStatus";

    public static final String SIGNAL_CHAIN_COMMAND_KEY = "HSSignalChainCommand";

    public static final String HS_SIGNAL_CHAIN_STATUS_KEY = "HSSignalChainStatus";

    /**
     * 信令解析服务运行状态
     */
    public static final String HS_B_SIGNAL_DECODE_SOFT_STATUS_KEY = "HSBganSignalDecodeSoftStatus";
    /**
     * 运维运控服务运行状态
     */
    public static final String HS_MAINTENANCE_SOFT_STATUS_KEY = "HSMaintenanceSoftStatus";
    /**
     * 装填瞄准服务运行状态
     */
    public static final String HS_ATTACK_SOFT_STATUS_KEY = "HSAttackSoftStatus";
    /**
     * 信息还原服务运行状态
     */
    public static final String HS_DATA_RESTORE_SOFT_STATUS_KEY = "HSDataRestoreSoftStatus";
    /**
     * 任务下发适配软件KEY
     */
    public static final String HS_WEAPON_TASK_MANAGER_KEY = "hsWeaponTaskManagerKey";

    /**
     * 接收窄点波束信息key
     */
    public static final String NARROW_BEAM_INFO = "NarrowBeamInfo";


    public static final String ATTACK_KEY = "Attack";

    public static final String ATTACK_STATUS_KEY = "AttackStatus";

    public static final String USER_DATA_SET = "UserDataSet";

    public static final String SERVICE_CODE = "seriveCode";



    public static final String DATA = "data";

    /**
     * 下发控制波束
     */
    public static final Integer COMMAND_CONTROL_SPOTBEAM = 0x50;

    /**
     * 下发控守通道
     */
    public static final Integer COMMAND_CONTROL_CHANNEL = 0x51;


    /**
     * 功率配置
     */
    public static final Integer STATION_CONFIG = 0x57;

    /**
     * FFT通道选择命令
     */
    public static final Integer FFT_CHANNEL_SELECT = 0x58;

    /**
     *功率配置回复
     */
    public static final Integer RES_STATION_CONFIG = 0xA9;

    /**
     * 下发攻击模式
     */
    public static final Integer COMMAND_ATTACK_MODE = 0xA1;

    /**
     * 请求模式Ⅱ的用户参数响应
     */
    public static final Integer ATTACK_2_USER_PARAM_RESP = 0xA9;

    /**
     * 攻击任务下发
     */
    public static final Integer COMMAND_TASK = 0xA2;

    /**
     * 严控用户
     */
    public static final Integer STRICT_CONTROL = 0x01;

    /**
     * 前向频点波束信息
     */
    public static final Integer NARROW_FWD_FREQ_INFO_1A = 0x1A;

    /**
     * 反向频点波束信息
     */
    public static final Integer NARROW_RET_FREQ_INFO_1B = 0x1B;

    /**
     * 设备配置
     */
    public static final Integer SPOT_BEAM_CONF = 0x60;

    /**
     * 控守列表
     */
    public static final Integer CONTROL_LIST = 0x61;

    /**
     * 设备配置
     */
    public static final Integer B_FPGA_CONFIG = 0x65;

    /**
     * 衰减控制命令响应
     */
    public static final Integer B_SIGNAL_ATTENUATION_RESP = 0x6B;

    /**
     * 卫星位置
     */
    public static final Integer SATELLITE_LIST = 0x11;

    /**
     * 前向频率
     */
    public static final Integer REGIONAL_L_BAND_FREQ = 0x12;

    /**
     * 区域波束
     */
    public static final Integer WIDE_DOTS = 0x13;

    /**
     * 窄点波束
     */
    public static final Integer NARROW_DOTS = 0x14;

    /**
     * 反向频率
     */
    public static final Integer REGIONAL_REGISTER_FREQ = 0x15;

    /**
     * 目标位置
     */
    public static final Integer TARGET_POSITION = 0x20;

    /**
     * 话音业务
     */
    public static final Integer VOICE_SERVICE = 0x21;

    /**
     * 短消息业务
     */
    public static final Integer MESSAGE_SERVICE = 0x22;

    /**
     * 分组业务
     */
    public static final Integer GROUPING_SERVICE = 0x23;

    public static final Integer UNKNOWN_CODE = 0;//Unknown

    public static final Integer SPEECH_CODE = 1;//Speech

    public static final Integer AUDIO_CODE = 2;//Audio

    public static final Integer UDI_ISDN_CODE = 3;//Udi_Isdn

    public static final Integer RDI_ISDN_CODE = 4;//Rdi_Isdn

    public static final Integer G3_FAX_CODE = 8;//G3_Fax

    public static final Integer VBD_CODE = 6;//Vbd

    public static final Integer SMS_CODE = 7;//Sms

    public static final Integer IP_CODE = 5;//Ip

    public static final Integer SIGNAL_DATA = 0x10;//SignalData

    /**
     * 攻击模式命令响应
     */
    public static final Integer ATTACK_RUNNER = 0xB1;

    /**
     * 攻击任务命令响应
     */
    public static final Integer ATTACK_TASK = 0xB2;

    /**
     * 攻击模式下 接收和攻击通道状态上报
     */
    public static final Integer ATTACK_SITUATION = 0xB3;

    /**
     * 攻击发送数据参数上报
     */
    public static final Integer ATTACK_DATA = 0xB4;

    /**
     * 攻击模式状态
     */
    public static final Integer ATTACK_STATUS = 0xB5;

    /**
     * 攻击模式I的任务状态
     */
    public static final Integer ATTACK_TASK_1_STATUS = 0xB6;

    /**
     * 攻击模式Ⅱ的任务状态
     */
    public static final Integer ATTACK_TASK_2_STATUS = 0xB7;

    /**
     * 攻击模式Ⅲ的任务状态
     */
    public static final Integer ATTACK_TASK_3_STATUS = 0xB8;

    /**
     * 模式I的用户状态
     */
    public static final Integer ATTACK_TASK_1_USER_STATUS = 0xB9;

    /**
     * 模式Ⅱ吸附终端状态
     */
    public static final Integer ATTACK_TASK_2_USER_STATUS = 0xBA;

    /**
     * 调试模式 按载荷类型发射数据状态
     */
    public static final Integer B_ATTACK_BEAR_TYPE_SIM_STATUS = 0xBC;

    /**
     * Ⅱ型反向信令
     */
    public static final Integer RET_SIGNAL_DATA = 0xBD;

    /**
     * 模式启动回复
     */
    public static final Integer ATTACK_RUNNER_START = 0xBE;

    /**
     * 模式停止回复
     */
    public static final Integer ATTACK_RUNNER_STOP = 0xBF;


    /**
     * 请求模式Ⅱ的用户参数
     */
    public static final Integer ATTACK_2_USER_PARAM_REQ  = 0xC1;

    /**
     * 模式I的用户跟踪情况
     */
    public static final Integer ATTACK_I_TRACKING_STATUS = 0xC9;

    /**
     * 波束图内用户数
     */
    public static final Integer SPOT_BEAM_USER_COUNT = 0x206;

    /**
     * 下发任务推送
     */
    public static final Integer ISSUE_TASK_TOPIC = 0x207;

    public static final Integer TASK_START = 1;

    public static final Integer TASK_STOP = 0;

    public static final String FPGA_RECV_CHANNAL_STATUS = "FPGARecvChannalStatus";

    public static final String FPGA_SEND_CHANNEL_STATUS = "FPGASendChannalStatus";


    /**
     * 温度和电压
     */
    public static final String TMP_AND_VOLTAGE = "TMPAndVoltage";

    /**
     * 温度和电压
     */
    public static final String MACHINE_INFO = "machineInfo";
    public static final String ADDA_INFO = "ADDAInfo";

    public static final String POWER_AMPLIFIER_INFO_LIST = "powerAmplifierInfoList";
    public static final String FLEET_ANTENNA_INFO_LIST = "fleetAntennaInfoList";
    // 终端或者卫星下发任务
    public static final String SATELLITE_ISSUE_TASK = "SATELLITE_ISSUE_TASK";

    public static final String ATTACK_REQUEST = "AttackRequest";



    /** ------------------------接收消息主题----------------------------- */
    // 接收武器任务
    public static final String WEAPON_TASK_ISSUE = "WEAPON_TASK_ISSUE";
    // 接收查询武器位置
    public static final String GET_WEAPON_POSITION = "GET_WEAPON_POSITION";
    // 接收修改武器任务状态
    public static final String WEAPON_TASK_STATUS_CHANGE = "WEAPON_TASK_STATUS_CHANGE";
    // 接收设置心跳时间
    public static final String SET_HEART_TIME = "SET_HEART_TIME";

    /** ------------------------发送消息主题----------------------------- */
    // 发送位置
    public static final String FEED_BACK_WEAPON_POSITION = "FEED_BACK_WEAPON_POSITION";
    // 发送任务状态
    public static final String FEED_BACK_WEAPON_TASK_STATUS = "FEED_BACK_WEAPON_TASK_STATUS";
    // 发送系统状态
    public static final String HS_SYSTEM_STATUS_KEY = "HS_SYSTEM_STATUS";


}
