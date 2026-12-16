package com.hssystem.vo.sysUser;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

@ApiModel(value="UserVO对象", description="用户")
@Data
public class UserVO {

    @ApiModelProperty(value = "token")
    private String token;

    @ApiModelProperty(value = "用户Id")
    private Long userId;

    @ApiModelProperty(value = "账号（不可重复）")
    private String account;

    @ApiModelProperty(value = "用户名称")
    private String userName;

    @ApiModelProperty(value = "角色")
    private Long roleId;

    @ApiModelProperty(value = "角色名称")
    private String roleName;

    @ApiModelProperty(value = "详情")
    private String details;

    @ApiModelProperty(value = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;


    @ApiModelProperty(value = "状态（0：默认 1：删除）")
    private Integer status;
    @ApiModelProperty(value = "最后登录时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date lastLogin;
    @ApiModelProperty(value = "更新时间")
    private Date updateTime;
}
