package com.hssystem.model.bganAttack;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 *
 * </p>
 *
 * @author xxxx
 * @since 2024-07-23
 */
@ApiModel(value = "TaskProcessEval对象", description = "")
@Data
public class TaskProcessEval implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "记录ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "任务ID")
    private String taskId;

    @ApiModelProperty(value = "信令ID")
    private Long signalDataId;

    @ApiModelProperty(value = "攻击信令ID")
    private Long attackSignalDataId;

    @ApiModelProperty(value = "结点类型")
    private Integer evalType;

    @ApiModelProperty(value = "信令ID")
    private Integer signalType;

    @ApiModelProperty(value = "节点名称")
    private String title;

    @ApiModelProperty(value = "来源， 0:评估 1:传递")
    private Integer source;

    @ApiModelProperty(value = "创建时间")
    private Date createTime;

    @ApiModelProperty(value = "更新时间")
    private Date updateTime;

    public TaskProcessEval() {
    }

    public TaskProcessEval(String taskId,Long signalDataId,Long attackSignalDataId, Integer evalType, Integer signalType, String title, Integer source) {
        this.taskId = taskId;
        this.signalDataId = signalDataId;
        this.attackSignalDataId = attackSignalDataId;
        this.evalType = evalType;
        this.signalType = signalType;
        this.title = title;
        this.source = source;
    }

}
