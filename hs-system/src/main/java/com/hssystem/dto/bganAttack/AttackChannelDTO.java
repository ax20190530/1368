package com.hssystem.dto.bganAttack;

import com.hssystem.vo.bganAttack.TaskVO;
import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.io.Serializable;

@ApiModel(value="AttackChannelVO", description="")
@Data
public class AttackChannelDTO implements Serializable {

    private Integer channelNo;

    private String taskId;

}
