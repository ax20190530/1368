package com.hssystem.common.kafka.model;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class KafkaRunnerStatus {

    /**
     *启动中模式ID
     */
    private String attackRunnerId;

    /**
     * 模式状态（0：待启动，1：启动中）
     */
    private Integer status;

    /**
     * 行动模式（1：Ⅰ型，2：Ⅱ型，3:Ⅲ型）
     */
    private Integer attackRunnerType;

    /**
     * 执行中的任务列表
     */
    private List<String> runTaskIdList = new ArrayList<>();

    /**
     * 新增Task列表
     */
    private List<String> newAddRunTaskIdList = new ArrayList<>();

}
