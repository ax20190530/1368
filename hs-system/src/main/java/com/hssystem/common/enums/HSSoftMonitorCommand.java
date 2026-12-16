package com.hssystem.common.enums;

public enum HSSoftMonitorCommand {

    /**
     * 启动服务
     */
    START_SERVICE(0),
    /**
     * 停止服务
     */
    STOP_SERVICE(1),
    /**
     * 重启服务
     */
    RESTART_SERVICE(2);

    private Integer type;

    HSSoftMonitorCommand(Integer type) {
        this.type = type;
    }

    public Integer getType(){
        return type;
    }
}
