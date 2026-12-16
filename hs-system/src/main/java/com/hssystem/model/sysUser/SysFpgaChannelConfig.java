package com.hssystem.model.sysUser;

import java.io.Serializable;
import java.util.Date;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * <p>
 * 
 * </p>
 *
 * @author xxxx
 * @since 2024-08-30
 */
@Data
@ApiModel(value="SysFpgaChannelConfig对象", description="")
public class SysFpgaChannelConfig implements Serializable {

    private static final long serialVersionUID=1L;

    @ApiModelProperty(value = "主键ID")
    @TableId(type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "通道配置名称")
    private String name;

    @ApiModelProperty(value = "是否启用（0-否，1-在用）")
    private Integer isUse;

    @ApiModelProperty(value = "xml读取数据")
    private String fpgaProcessInfo;
    @ApiModelProperty(value = "描述")
    private String details;
    @ApiModelProperty(value = "版本号")
    private String version;

    @ApiModelProperty(value = "创建时间")
    private Date createTime;

    @ApiModelProperty(value = "创建人")
    private String createUser;

    @ApiModelProperty(value = "是否删除")
    @TableLogic(value = "0",delval = "id")
    private Integer deleteFlag;



}
