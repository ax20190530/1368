package com.hssystem.vo.bgan;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * <p>
 * 
 * </p>
 *
 * @author xxxx
 * @since 2024-11-06
 */
@ApiModel(value="BUserInfo对象", description="")
@Data
public class BUserInfoVO implements Serializable {

    private static final long serialVersionUID=1L;

    @ApiModelProperty(value = "用户id")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "用户名称")
    private String name;

    @ApiModelProperty(value = "国别")
    private String country;

    @ApiModelProperty(value = "备注")
    private String description;

    @ApiModelProperty(value = "创建用户")
    private String createUserName;
    @ApiModelProperty(value = "创建用户ID")
    private Integer createUserId;

    @ApiModelProperty(value = "创建时间")
    private Date createTime;

    @ApiModelProperty(value = "更新时间")
    private Date updateTime;

    @ApiModelProperty(value = "严控类型")
    private Integer importantLevel;

    @ApiModelProperty(value = "IMSI集合")
    private List<String> imsiList;

    @ApiModelProperty(value = "IMEI集合")
    private List<String> imeiList;


}
