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
 * @since 2024-07-30
 */
@ApiModel(value="FecDataHistory对象", description="")
@Data
public class FecDataHistory implements Serializable {

    private static final long serialVersionUID=1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "载荷类型id")
    private Integer bearTypeId;

    @ApiModelProperty(value = "需要发送的文件时间")
    private String data;

    @ApiModelProperty(value = "数据名称")
    private String name;

    @ApiModelProperty(value = "创建时间")
    private Date createTime;
}
