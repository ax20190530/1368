package com.hssystem.dto.sysUser;

import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.util.List;

@ApiModel(value="RoleDTO对象", description="角色")
@Data
public class RoleDTO {

    private Long id;

    //@NotBlank(message = "用户不能为空")
    private String name;

    private String details;

    private Integer status;

    private List<Long> permissionIds;

}
