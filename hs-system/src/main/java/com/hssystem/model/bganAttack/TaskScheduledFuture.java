package com.hssystem.model.bganAttack;

import lombok.Data;

import java.util.concurrent.ScheduledFuture;

@Data
public class TaskScheduledFuture {

    private Integer status;

    private String taskId;

    private Integer workingMode;

    private ScheduledFuture<?> scheduledFuture;
}
