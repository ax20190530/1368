package com.hssystem.common.enums;

/**
 * 软件状态
 */
public enum SoftwareState {

    /**
     * 暂停
     */
    AUTO_TASK_STOPPED("自动任务暂停"),

    /**
     * 暂停中
     */
    TASK_STOP_PENDING("自动任务暂停中"),

    /**
     * 运行中
     */
    AUTO_TASK_RUNNING("自动任务运行中"),

    /**
     * 手动任务运行中
     */
    MANUAL_TASK_RUNNING("手动任务运行中"),

    /**
     * 手动任务停止
     */
    MANUAL_TASK_STOPPED("手动任务停止");

    private String desc;


    SoftwareState(String desc) {
        this.desc = desc;
    }

    public String getDesc(){
        return desc;
    }
}
