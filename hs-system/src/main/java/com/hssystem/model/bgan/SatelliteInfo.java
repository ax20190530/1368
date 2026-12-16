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
 * @since 2024-07-18
 */
@ApiModel(value="SatelliteInfo对象", description="")
@Data
public class SatelliteInfo implements Serializable {

    private static final long serialVersionUID=1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "卫星ID")
    private Integer satelliteId;

    @ApiModelProperty(value = "卫星编号")
    private Integer noradId;

    @ApiModelProperty(value = "卫星名称")
    private String satelliteName;

}
