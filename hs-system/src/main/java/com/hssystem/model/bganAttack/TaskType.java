package com.hssystem.model.bganAttack;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * <p>
 * 
 * </p>
 *
 * @author xxxx
 * @since 2024-03-25
 */
@ApiModel(value="TaskType对象", description="")
@Data
public class TaskType implements Serializable {

    private static final long serialVersionUID=1L;

    @ApiModelProperty(value = "任务类型id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    @ApiModelProperty(value = "任务类型名称")
    private String name;

    @ApiModelProperty(value = "svg名称")
    private String svgName;

    @ApiModelProperty(value = "是否可用")
    private Integer used;

}
