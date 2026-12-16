package com.hssystem.common.enums;

/**
 * 通用常量信息
 *
 */
public enum SpotBeamTypeEnum {
    GLOBAL("Global",0,"全球波束"),
    REGIONAL("Regional",1,"区域波束"),
    NARROW("Narrow",2,"窄点波束");

    private String key;
    private Integer type;
    private String label;

    SpotBeamTypeEnum(String key,Integer type,String label){
        this.key = key;
        this.type = type;
        this.label = label;
    }

    public String getKey() {
        return key;
    }

    public Integer getType() {
        return type;
    }

    public String getLabel() {
        return label;
    }

    public static Integer getType(String key) {
        for (SpotBeamTypeEnum s : SpotBeamTypeEnum.values()) {
            if (s.getKey().equals(key))return s.getType();
        }
        return null;
    }

    public static String getLabel(String key) {
        for (SpotBeamTypeEnum s : SpotBeamTypeEnum.values()) {
            if (s.getKey().equals(key))return s.getLabel();
        }
        return null;
    }
}
