package com.hssystem.common.kafka.model;

import com.hssystem.common.enums.AppModular;
import com.hssystem.common.enums.HSSoftStatusType;
import lombok.Data;

import java.util.Date;

/**
 * 软件程序的服务状态
 */
@Data
public class ServiceInfo {
    /**
     * 模块名称
     */
    AppModular appModular;

    /**
     * 模块启动时间
     */
    String startTime;

    /**
     * 运行状态
     */
    HSSoftStatusType softStatusType;

    Date updateTime;

    public ServiceInfo() {}

    public ServiceInfo(AppModular appModular) {
        this.appModular = appModular;
        this.startTime = "";
        this.softStatusType = HSSoftStatusType.UNKNOWN;
        updateTime = new Date();
    }
}
