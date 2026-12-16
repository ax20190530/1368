package com.hssystem.common.enums;

/**
 * 系统各大功能模块
 */
public enum AppModular {
    /**
     * 其他模块
     */
    OTHERS(0,"Others"),

    /**
     * FPGA 载荷
     */
    BGAN_FPGA(1,"BGAN_FPGA"),

    /**
     * 信令解析
     */
   BGAN_SIGNAL_DECODE(2,"BganSignalDecode"),

    /**
     * 运维运控
     */
    MAINTENANCE(3, "Maintenance"),

    /**
     * 装填瞄准
     */
    BGAN_ATTACK(4,"Attack"),

    /**
     * 显控后台管理
     */
    BGAN_DC_MANAGEMENT(5, "DC_MANAGEMENT"),

    /**
     * 信息还原模块
     */
    DATA_RESTORE(6,"DATA_RESTORE"),

    /**
     * 评估
     */
    DATA_EVALUATION(7, "DATA_EVALUATION"),

    /**
     * 芯片
     */
    CHIP_INFO(10, "CHIP_INFO"),
    /**
     * 链路
     */
    SIGNAL_CHAIN(11, "SIGNAL_CHAIN"),
    /**
     * 设备
     */
    MACHINE_INFO(12, "MACHINE_INFO"),
    /**
     * 服务
     */
    SERVICE(13, "SERVICE"),
    /**
     * 任务下发适配软件
     */
    WEAPON_TASK_MANAGER(14,"WEAPON_TASK_MANAGER"),;

    private int key;
    private String value;

    AppModular(int key, String value) {
        this.key = key;
        this.value = value;
    }

    public int getKey() { return key; }
    public String getValue() { return value;}

    public static AppModular getByKey(int key) {
        AppModular bganPayloadTypeEnum = OTHERS;
        for(AppModular e : AppModular.values()) {
            if(e.getKey() == key) {
                bganPayloadTypeEnum = e;
            }
        }
        return bganPayloadTypeEnum;
    }

    public static String getValue(int key) {
        switch(key) {
            case 1: return BGAN_FPGA.getValue();
            case 2: return BGAN_SIGNAL_DECODE.getValue();
            case 3: return MAINTENANCE.getValue();
            case 4: return BGAN_ATTACK.getValue();
            case 5: return BGAN_DC_MANAGEMENT.getValue();
            case 6: return DATA_RESTORE.getValue();
            case 7: return DATA_EVALUATION.getValue();
            case 0x00:
            default: return OTHERS.getValue();
        }
    }
}
