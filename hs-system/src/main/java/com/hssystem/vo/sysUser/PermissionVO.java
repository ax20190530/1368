package com.hssystem.vo.sysUser;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@ApiModel(value="PermissionVO对象", description="权限")
@Data
public class PermissionVO {
    @ApiModelProperty(value = "权限id")
    private Long id;

    @ApiModelProperty(value = "权限名称")
    private String name;

    @ApiModelProperty(value = "权限详情")
    private String details;

    @ApiModelProperty(value = "父权限id")
    private List<PermissionVO> subPermissions;
}
