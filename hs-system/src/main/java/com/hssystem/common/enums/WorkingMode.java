package com.hssystem.common.enums;

/**
 * 工作模式
 *
 * @author wendy
 */
public enum WorkingMode {

    /**
     * 侦察模式
     */
    BGAN_RECONNAISSANCE_MODE(0x00, "Reconnaissance Mode"),

    /**
     * 灵巧式干扰， 反向链路信号生成模式
     */
    BGAN_RET_SIMULATOR(0x01, "RET Signal Simulator"),

    /**
     * 软卫星， 系统信号生成模式
     */
    BGAN_SYS_SIMULATOR(0x02, "System Signal Simulator"),

    /**
     * 软终端， 终端信号生成模式
     */
    BGAN_TERMINAL_SIMULATOR(0x03, "Terminal Simulator");

    private Integer key;
    private String value;

    WorkingMode(Integer key, String value) {
        this.key = key;
        this.value = value;
    }

    public Integer getKey() { return key; }
    public String getValue() { return value;}

    public static WorkingMode getByKey(int key) {
        WorkingMode bganPayloadTypeEnum = BGAN_RECONNAISSANCE_MODE;
        for(WorkingMode e : WorkingMode.values()) {
            if(e.getKey() == key) {
                bganPayloadTypeEnum = e;
            }
        }
        return bganPayloadTypeEnum;
    }

    public static String getValue(int key) {
        switch(key) {
            case 0x01: return BGAN_RET_SIMULATOR.getValue();
            case 0x02: return BGAN_SYS_SIMULATOR.getValue();
            case 0x03: return BGAN_TERMINAL_SIMULATOR.getValue();
            case 0x00:
            default: return BGAN_RECONNAISSANCE_MODE.getValue();
        }
    }
}
