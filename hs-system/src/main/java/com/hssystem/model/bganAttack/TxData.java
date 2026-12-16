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
@ApiModel(value="TxData对象", description="")
@Data
public class TxData implements Serializable {

    private static final long serialVersionUID=1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "数据标识")
    private String name;

    @ApiModelProperty(value = "0: 波束 1：SMS  2：语音：3： 位置")
    private Integer type;

    @ApiModelProperty(value = "短信内容")
    private String context;

    @ApiModelProperty(value = "数据存储的文件路径")
    private String filePath;

    @ApiModelProperty(value = "位置信息")
    private String position;

}
