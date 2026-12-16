package com.hssystem.controller.sysUser;


import com.hssystem.annotation.OperatorLogAnnotation;
import com.hssystem.common.base.CommonResult;
import com.hssystem.common.constant.SysUserConstants;
import com.hssystem.model.sysUser.Permission;
import com.hssystem.service.sysUser.PermissionService;
import com.hssystem.vo.sysUser.PermissionVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author xxxx
 * @since 2024-07-02
 */
@RestController
@RequestMapping("/permission")
@Api(tags = "权限管理")
@Slf4j
public class PermissionController {
    @Resource
    private PermissionService permissionService;

    @GetMapping("/query")
    @ApiOperation(value = "查询所有权限")
    public CommonResult<List<PermissionVO>> query() {
        List<PermissionVO> permissions = permissionService.getAllPermission();
        if(permissions != null && !permissions.isEmpty()) {
            return CommonResult.success(permissions);
        }else {
            return CommonResult.error("查询异常");
        }
    }

    @GetMapping("/queryUrl")
    @ApiOperation(value = "查询所有权限URL")
    public CommonResult<List<Permission>> queryUrl() {
        List<Permission> permissions = permissionService.getAllPermissionUrl();
        if(permissions != null && !permissions.isEmpty()) {
            return CommonResult.success(permissions, SysUserConstants.SUC_QUERY_PERMISSION_MSG);
        }else {
            return CommonResult.error(SysUserConstants.ERR_QUERY_PERMISSION_MSG);
        }
    }

}

