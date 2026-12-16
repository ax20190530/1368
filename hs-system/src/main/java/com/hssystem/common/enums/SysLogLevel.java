package com.hssystem.common.enums;

public enum SysLogLevel {

    TRACE("TRACE"),

    INFO("INFO"),

    WARN("WARN"),

    ERROR("ERROR");

    private String level;

    SysLogLevel(String level) {
        this.level = level;
    }

    public String getLevel(){
        return level;
    }
}
