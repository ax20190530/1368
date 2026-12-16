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
@ApiModel(value="UeClass对象", description="")
@Data
public class UeClass implements Serializable {

    private static final long serialVersionUID=1L;

    @ApiModelProperty(value = "类型编码")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    @ApiModelProperty(value = "类型定义")
    private String type;

    @ApiModelProperty(value = "详细信息")
    private String detail;

}
