package com.hssystem.model.system;

import lombok.Data;

import java.util.Date;

@Data
public class StatusAndTime {
    // 状态 true-超出或低于预警值
    private Boolean isErr;
    // 状态时间
    private Date time;

    public StatusAndTime(Boolean isErr,Date time){
        this.isErr = isErr;
        this.time = time;

    }
}
