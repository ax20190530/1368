package com.hssystem.model.bganAttack;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import java.time.LocalDateTime;
import java.io.Serializable;
import java.util.Date;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * <p>
 * 
 * </p>
 *
 * @author xxxx
 * @since 2025-03-06
 */

@Data
@ApiModel(value="AttackChannel对象", description="")
public class AttackChannel implements Serializable {

    private static final long serialVersionUID=1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "攻击通道号")
    private Integer channelNo;

    @ApiModelProperty(value = "行动ID")
    private String taskId;

    @ApiModelProperty(value = "更新时间")
    private Date updateTime;

    public AttackChannel(){

    }

    public AttackChannel(Integer channelNo,String taskId){
        this.channelNo = channelNo;
        this.taskId = taskId;
    }

}
