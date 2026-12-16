package com.hssystem.common.enums;

public enum HSSoftStatusType {

    /**
     * 未知
     */
    UNKNOWN(-1),
    /**
     * 运行中
     */
    RUN_STATUS(0),

    /**
     * 停止
     */
    STOP_STATUS(1),

    /**
     * 重启中
     */
    RESETTING_STATUS(2),

    /**
     * 初始化
     */
    INIT_STATUS(3),

    /**
     * 停止中
     */
    STOPPING_STATUS(4);

    private Integer type;

   HSSoftStatusType(Integer type) {
        this.type = type;
    }

    public Integer getType(){
        return type;
    }

    public static HSSoftStatusType fromInt(Integer type){
       for (HSSoftStatusType item : HSSoftStatusType.values()) {
           if (item.getType().equals(type)) {
               return item;
           }
       }
       return UNKNOWN;
    }
}
