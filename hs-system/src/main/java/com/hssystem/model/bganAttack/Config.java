package com.hssystem.model.bganAttack;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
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
@ApiModel(value="Config对象", description="")
@Data
public class Config implements Serializable {

    private static final long serialVersionUID=1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "DA 通道号， 0开始 0~1")
    @TableField("DA_number")
    private Integer daNumber;

    @ApiModelProperty(value = "发射功率")
    @TableField("TX_power")
    private Integer txPower;

    @ApiModelProperty(value = "延时")
    @TableField("SID")
    private String sid;

    @ApiModelProperty(value = "收发设备工作模式  1： I型 灵巧式  2：软卫星 3： 软终端")
    private Integer workingMode;

    private String updateTime;

}
