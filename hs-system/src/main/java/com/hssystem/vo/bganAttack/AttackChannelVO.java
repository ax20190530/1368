package com.hssystem.vo.bganAttack;

import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.io.Serializable;

@ApiModel(value="AttackChannelVO", description="")
@Data
public class AttackChannelVO implements Serializable {

    private Integer channelNo;

    private String taskId;

    private TaskVO taskDetails;

}
