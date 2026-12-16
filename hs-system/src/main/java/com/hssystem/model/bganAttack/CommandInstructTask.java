package com.hssystem.model.bganAttack;

import lombok.Data;

import java.util.concurrent.ScheduledFuture;

@Data
public class CommandInstructTask {

    private Integer start;

    private String taskId;

    private Task task;

    private Boolean isTiming;

    public CommandInstructTask(){

    }

    public CommandInstructTask(Integer start,String taskId,Task task,Boolean isTiming){
        this.start = start;
        this.taskId = taskId;
        this.task = task;
        this.isTiming = isTiming;
    }

}
