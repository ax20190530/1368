package com.hssystem.model.sysUser;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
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
 * @since 2024-10-22
 */
@ApiModel(value="TrainingModeLog对象", description="")
@Data
public class TrainingModeLog implements Serializable {

    private static final long serialVersionUID=1L;

    @ApiModelProperty(value = "主键ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "训练ID")
    private String trainingId;

    @ApiModelProperty(value = "类型（1-操作记录，2-操作正常，3-操作异常）")
    private Integer type;

    @ApiModelProperty(value = "任务模块（1-任务新增）")
    private String tackModule;

    @ApiModelProperty(value = "描述")
    private String details;

    @ApiModelProperty(value = "创建时间")
    private Date createTime;
}
