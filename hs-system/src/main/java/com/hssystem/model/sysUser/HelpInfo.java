package com.hssystem.model.sysUser;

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
 * @since 2024-08-07
 */
@ApiModel(value="HelpInfo对象", description="")
@Data
public class HelpInfo implements Serializable {

    private static final long serialVersionUID=1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "标题")
    private String title;

    @ApiModelProperty(value = "类型  0： 设备组成 1: 工作模式说明  2：使用说明")
    private Integer infoType;

    @ApiModelProperty(value = "简介")
    private String details;

    @ApiModelProperty(value = "详细内容")
    private String content;

    @ApiModelProperty(value = "保留字段1")
    private String res1;

    @ApiModelProperty(value = "保留字段2")
    private String res2;
}
