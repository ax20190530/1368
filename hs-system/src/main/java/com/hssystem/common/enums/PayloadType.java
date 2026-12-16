package com.hssystem.common.enums;

/**
 * 传递的数据类型标识
 */
public enum PayloadType {

    UNKNOWN(0),

    // Monitor Command
    B_SIGNAL_DECODE_SOFT_MONITOR_COMMAND(0x41),
    MAINTENANCE_SOFT_MONITOR_COMMAND(0x42),
    ATTACK_SOFT_MONITOR_COMMAND(0x43),
    DATA_RESTORE_SOFT_MONITOR_COMMAND(0x44),
    HS_FLEET_ANTENNA_COMMAND(0x45),




    /**
     * FPGA数据输出存储控制
     */
    PAYLOAD_TYPE_FPGA_DATA_SAVE (0x52),

    PAYLOAD_TYPE_CONTROL_SIGNAL_CHAIN(0x62),

    /**
     * 载荷类型数据发送payloadtype
     */
    PAYLOAD_TYPE_SEND_BEAR_TYPE_DATA (0xA3),


    // 显控给web页面
    /**
     *  D2000/Arm机器运行状态
     */
    PAYLOAD_TYPE_MACHINE_INFO (0x202),

    // FPGA配置
    B_CMD_FPGA_CONFIG(0x53),

    /**
     * 温度与电压
     */
    PAYLOAD_TYPE_TMP_AND_VOLTAGE (0x203);

    private Integer type;

    PayloadType(Integer type) {
        this.type = type;
    }

    public Integer getType(){
        return type;
    }

}
