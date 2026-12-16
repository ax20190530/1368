#pragma once

enum class OutputInterfacePayloadType
{
// Topic: BGANSignal, key: BGANSignalConfigStatus // Bgan信令解析配置信息
	B_IMPORTANCE_USER_INFO       = 0x01,    // 重要用户配置

	B_SATELLITE_LOCATION_MAP     = 0x11,
	B_AREA_FWD_FREQ_LIST         = 0x12,
	B_AREA_SPOT_BEAM_MAP         = 0x13,
	B_NARROW_SPOT_BEAM_MAP       = 0x14,
	B_AREA_RET_FREQ_LIST         = 0x15,
							     
	B_NARROW_FWD_FREQ_INFO       = 0x1A,
	B_NARROW_RET_FREQ_INFO       = 0x1B,
	B_NARROW_SPOT_BEAM_ID        = 0x1C,
							     
	USER_POSITION_INFO           = 0x20,
	USER_VOICE_DATA_INFO         = 0x21,
	USER_SMS_DATA_INFO           = 0x22,
	USER_IP_DATA_INFO            = 0x23,
	USER_FAX_DATA_INFO           = 0x24,
	USER_ESTABLISH_INFO          = 0x25,   // 用户建链信息
							     
	USER_SIGNAL_INFO             = 0x10,

// Topic: HSStatus
	B_SIGNAL_DECODE_SOFT_STATUS  = 0x31,
	MAINTENANC_SOFT_STATUS       = 0x32,
	ATTACK_SOFT_STATUS           = 0x33,

// Topic: HSStatus, key: HardwareStatus 硬件状态
    HS_FLEET_ANTENNA_STATUS       = 0x37,      // 运维运控发送天线状态
	HS_SPY_ON_HARDWARE_STATUS_KEY = 0x38,      // 运维运控发送硬件状态
	HS_POWER_AMPLIFIER_STATUS     = 0x39,      // 运维运控发送功放状态

// Monitor Command
    B_SIGNAL_DECODE_SOFT_MONITOR_COMMAND = 0x41,
	MAINTENANC_SOFT_MONITOR_COMMAND = 0x42,
	B_ATTACK_SOFT_MONITOR_COMMAND   = 0x43,
	HS_POWER_AMPLIFIER_COMMAND      = 0x44,   // 下发功放配置
	HS_FLEET_ANTENNA_COMMAND        = 0x45,   // 下发天线配置

// Topic: Command, key: FPGACommand 控制控守通道
	B_CMD_SPOT_BEAM_ID           = 0x50,
	B_CMD_MANUAL_OPERATION_FREQ  = 0x51,
	B_CMD_FPGA_DATA_SAVE         = 0x52,      // FPGA数据输出存储控制
	B_CMD_FPGA_CONFIG            = 0x53,      // FPGA配置
	B_CMD_PILOT_FREQUENCY_CONFIG = 0X55,      // 导频配置
	B_CMD_SIGNAL_ACQUISITION     = 0X56,      // 模拟采集命令
	B_CMD_ATTENUATION_CONFIG	 = 0x57,	  // 衰减控制命令
	B_FFT_CHANNEL_SELECT         = 0x58,	  // FFT通道选择命令

// Topic: Command, key: SignalParseCommand 命令下发->SignalParseCommand
    B_CMD_IMPORTANCE_USER        = 0x54,      // 重要用户配置

// Topic: Maintenance, key: FPGAChannlStatus 控守通道状态
	B_STATUS_SPOT_BEAM_ID        = 0x60,
	B_STATUS_FPGA_CHANNEL        = 0x61,
	B_STATUS_FPGA_OUT_DATA       = 0x62,      // FPGA 保存输出数据状态
	B_MAINTENANCE_ATTACK_START   = 0x63,      // 运维运控收到攻击模式开始
	B_MAINTENANCE_ATTACK_STOP    = 0x64,      // 运维运控收到攻击模式结束
	B_FPGA_CONFIG                = 0x65,
	B_PILOT_FREQUENCY_CONFIG     = 0x66,      // 返回B_CMD_PILOT_FREQUENCY_CONFIG配置成功失败
	B_PILOT_FREQUENCY_DATA       = 0x67,      // 导频信息
	B_SIGNAL_ACQUISITION_RESP    = 0x68,      // 模拟采集命令响应
	B_FPGA_CHANNEL_CONFIG_RESP   = 0x69,      // 上报每次FPGA配置
	HS_DRIVES_LOCATION_STATUS    = 0x6A,      // 设备GPS位置
	B_SIGNAL_ATTENUATION_RESP	 = 0x6B,	  // 衰减控制命令响应
	
// Topic: Command, key: Attack 攻击任务下发
    B_ATTACK_MASTER_CONTROL_COM  = 0xA1,      // I,II,III三种攻击类型启动或停止命令。
	B_ATTACK_TASK_COM            = 0xA2,      // 攻击任务下发命令。
	B_ATTACK_BEAR_TYPE_SIM_COM   = 0xA3,      // 载荷类型模拟
	B_ATTACK_REJECT_COM          = 0xA4,      // 区域阻断
	B_ATTACK_II_USER_PARAM_RESP  = 0xA9,      // 请求模式II的用户参数响应

// Topic: Attack, key AttackStatus
    B_ATTACK_COMMAND_RESPONES    = 0xB1,     // attack命令响应
    B_ATTACK_TASK_COMMAND_RESPONES = 0xB2,   // attack 任务命令响应
	B_ATTACK_FPGA_CHANNEL_STATUS = 0xB3,     // 攻击状态时的FPGA发送和接收通道的状态
	B_ATTACK_DATA_SEND_REPORT    = 0xB4,     // 攻击发送数据的相关参数上报
	B_ATTACK_MODEL_STATUS        = 0xB5,     // 攻击模式状态
	B_ATTACK_I_TASK_STATUS       = 0xB6,     // 模式I的任务状态
	B_ATTACK_II_TASK_STATUS      = 0xB7,     // 模式II的任务状态
	B_ATTACK_III_TASK_STATUS     = 0xB8,     // 模式III的任务状态

	B_ATTACK_I_USER_STATUS       = 0xB9,     // 模式I的用户状态
	B_ATTACK_II_USER_STATUS      = 0xBA,     // 模式II的用户状态
	B_ATTACK_III_USER_STATUS     = 0xBB,     // 模式III的用户状态

	B_ATTACK_BEAR_TYPE_SIM_STATUS= 0xBC,     // 载荷类型模拟状态

	B_ATTACK_RECV_USER_SIGNAL    = 0xBD,     // 装填收到用户信令信息

// Topic: Attack, key AttackCommand
    B_ATTACK_COMMAND_ATTACK_MODEL_START = 0xBE,
    B_ATTACK_COMMAND_ATTACK_MODEL_STOP  = 0xBF,

// Topic: Attack, key AttackRequest
	B_ATTACK_II_USER_PARAM_REQ = 0xC1,      // 请求模式II的用户参数

// Topic: Attack, key AttackStatus
	B_ATTACK_I_TRACKING_STATUS = 0xC9,     // 模式I的用户跟踪情况


// Topic: BganUserTrackingReq,  key: BganUserTrackingSimulateI
    B_USER_TRACKING_SIMULATE_REQ  = 0xE1,
// Topic: BganUserTrackingResp, key: BganUserTrackingSimulateI
	B_USER_TRACKING_SIMULATE_RESP = 0xF1,
};

enum class HSSoftStatusType
{
	RUN_STATUS = 0,
	STOP_STATUS = 1,
	RESETTING_STATUS = 2,
	INIT_STATUS = 3,
	STOPPING_STATUS = 4
};

enum class HSSoftMonitorCommand
{
	START   = 0,
	STOP    = 1,
	RESTART = 2
};

enum class HSAPPModelType
{
	Others = 0,
	FPGA = 1,
	BganSignalDecode = 2,
	Maintenance = 3,
	BganSimluate = 4,
	BganDCManagement = 5,
	DataRestore = 6,
	DataEvaluation = 7
};

enum class HSImportanceUserLevel
{
	NotMonitorLevel        = -1,
	DefaultLevel           = 0,
	ElementaryMonitorLevel = 1,
	ImportanceMonitorLevel = 2
};

#define HS_FPGA_DATA_TYPE_NUMBER (5)
enum class HSFPGADataType
{
	ddcData = 0,         // DDC数据
	detectionData = 1,   // 检测数据
	demoData = 2,        // 解调数据
	decodeData = 3,      // 译码数据
	fftData = 4          // FFT数据
};

enum class SimulateTaskType
{
	//SpyOn = 0,   // 侦察
	I     = 1,
	II    = 2,
	III   = 3,
	IIII  = 4,
};

enum class SimulateTaskStatus
{
	wait               = 0,           // 等待
	run                = 1,           // 执行中
	stopSuccess        = 2,           // 执行成功
	stopError          = 3,           // 执行失败
	stopByStopCommand  = 4,           // 收到停止执行命令停止任务
	stopByTaskStop     = 5            // 收到攻击模式停止命令停止任务
};

enum class SimulateIUserStatus
{
	spyOn = 0,             // 侦察中
	interference = 1,      // 干扰中
	taskStop = 2           // 任务结束
};

enum class AttackCommandRespCase
{
	success = 0,
	running,
	stopping,
	attackRunnerIdErr,
	attackRunnerIsNotRunning,
	attackRunnerIsRunning,
	attackRunnerIsStopping,
	attackRunnerTypeIsErr,
	attackRunnerTaskIdRepeat,
	attackRunnerNotFindTaskId,
	attackChannelAllocationErr,
	attackRunnerModelIIIHaveTaskRun,
	attackRunnerModelIIITaskIsStop,
	taskIsRunning,
	taskIChannelErr,
	//II
	attackTaskNotFindIMSIInRinnerConfig,
	attackTaskNotInRinnerConfig
};

// kafka
// BganSignalDecode
#define BGAN_SIGNAL_TOPIC         "BGANSignal"
								  
// SignalDecode					  
#define BROADCAST_KET             "Broadcast"
#define USER_POSITION_INFO_KEY    "Position"
#define USER_DATA_INFO_KEY        "UserData"
#define USER_SIGNAL_INFO_KEY      "Signal"
#define USER_ESTABLISH_INFO_KEY   "UserEstablish"
#define NARROW_BEAM_INFO_KEY      "NarrowBeamInfo"
#define BGAN_SIGNAL_CON_STATUS_KEY "BGANSignalConfigStatus"
								  
// Command						  
#define COMMAND_TOPIC             "Command"
								  
#define FPGA_COMMAND_KEY          "FPGACommand"
#define SIGNAL_PARSE_COMMAND_KEY  "SignalParseCommand"
#define ATTACK_KEY                "Attack"

// Maintenance
#define MAINTENANCE_TOPIC         "Maintenance"
								  
#define FPGA_CHANNAL_STATUS_KEY   "FPGAChannalStatus"
								  
// status						  
#define HS_STATUS_TOPIC           "HSStatus"

#define HS_B_SIGNAL_DECODE_SOFT_STATUS_KEY  "HSBganSignalDecodeSoftStatus"
#define HS_MAINTENANCE_SOFT_STATUS_KEY      "HSMaintenanceSoftStatus"
#define HS_ATTACK_SOFT_STATUS_KEY           "HSAttackSoftStatus"
#define HS_HARDWARE_STATUS_KEY              "HSHardwareStatus"

// MonitorCommand
#define MONITOR_COMMAND_TOPIC   "MonitorCommand"

#define MONITOR_BGAN_SIGNAL_DECODE_SOFT_COMMAND_KEY "BganSignalDecode"
#define MONITOR_MAINTENANCE_SOFT_COMMAND_KEY        "Maintenance"
#define MONITOR_BGAN_ATTACK_SOFT_COMMAND_KEY        "Attack"

// Attack
#define ATTACK_TOPIC            "Attack"

#define ATTACK_STATUS_KEY       "AttackStatus"
#define ATTACK_COMMAND_KEY      "AttackCommand"
#define ATTACK_REQUEST_KEY      "AttackRequest"


// SATELLITE_ISSUE_TASK
#define HS_SATELLITE_ISSUE_TASK_TOPIC "SATELLITE_ISSUE_TASK"


#define BGAN_USER_TRACKING_REQ_TOPIC  "BganUserTrackingReq"
#define BGAN_USER_TRACKING_RESP_TOPIC "BganUserTrackingResp"

#define BGAN_USER_TRACKING_SIMULATE_I_KEY "BganUserTrackingSimulateI"