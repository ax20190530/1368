package com.hssystem.dto.sysUser;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@ApiModel(value="UserDTO对象", description="用户")
@Data
public class UserDTO {

    @ApiModelProperty(value = "用户Id")
    private Long userId;

    @ApiModelProperty(value = "账号（不可重复）")
    private String account;

    @ApiModelProperty(value = "密码")
    private String password;

    @ApiModelProperty(value = "用户名称")
    private String userName;

    @ApiModelProperty(value = "角色")
    private Long roleId;

    @ApiModelProperty(value = "详情")
    private String details;

    @ApiModelProperty(value = "管理员ID")
    private Long adminId;

    @ApiModelProperty(value = "旧密码")
    private String oldPassword;

    @ApiModelProperty(value = "token")
    private String token;

}
