package com.hssystem.model.bganAttack;

import lombok.Data;

import java.util.concurrent.ScheduledFuture;

@Data
public class RunnerScheduledFuture {

    private Integer status;

    private String runnerId;

    private Integer workingMode;

    private ScheduledFuture<?> scheduledFuture;
}
