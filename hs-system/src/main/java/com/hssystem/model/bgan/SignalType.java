package com.hssystem.model.bgan;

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
 * @since 2024-04-08
 */
@ApiModel(value="SignalType对象", description="")
@Data
public class SignalType implements Serializable {

    private static final long serialVersionUID=1L;

    @ApiModelProperty(value = "类型编码")
    private Integer id;

    @ApiModelProperty(value = "信令类型")
    private String signalName;

    private String signalType;

    private String description;

}
