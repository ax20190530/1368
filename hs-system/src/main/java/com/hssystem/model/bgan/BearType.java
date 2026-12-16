package com.hssystem.model.bgan;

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
 * @since 2024-05-16
 */
@ApiModel(value="BearType对象", description="")
@Data
public class BearType implements Serializable {

    private static final long serialVersionUID=1L;


    @ApiModelProperty(value = "id")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "载荷类型 id")
    private Integer bearId;

    @ApiModelProperty(value = "载荷类型")
    private String bearName;

    @ApiModelProperty(value = "适用范围 Regional、Narrow")
    private String scope;

}
