package com.hssystem.vo.sysUser;

import com.baomidou.mybatisplus.annotation.TableLogic;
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
 * @since 2024-10-16
 */
@ApiModel(value="SafetyParamConfig对象", description="")
@Data
public class SafetyParamConfigVO implements Serializable {

    private static final long serialVersionUID=1L;

    @ApiModelProperty(value = "id")
    private Long id;
    @ApiModelProperty(value = "imsi号")
    private String imsi;
    @ApiModelProperty(value = "导入用户ID")
    private Integer userId;
    @ApiModelProperty(value = "导入用户名称")
    private String userName;
    @ApiModelProperty(value = "导入时间")
    private Date createTime;
    @ApiModelProperty(value = "保留字段1")
    private Integer rest1;
    @ApiModelProperty(value = "保留字段2")
    private String rest2;
    @ApiModelProperty(value = "描述")
    private String details;
    @ApiModelProperty(value = "电话")
    private String phoneNumber;
    @ApiModelProperty(value = "是否删除(0-否)")
    @TableLogic(value = "0",delval = "id")
    private Integer deleteFlag;
}
