package com.hssystem.controller.sysUser;


import com.hssystem.annotation.OperatorLogAnnotation;
import com.hssystem.common.base.CommonResult;
import com.hssystem.common.constant.SysUserConstants;
import com.hssystem.dto.sysUser.RoleDTO;
import com.hssystem.model.sysUser.Role;
import com.hssystem.service.sysUser.RoleService;
import com.hssystem.vo.sysUser.RoleVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ServerErrorException;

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
@RequestMapping("/role")
@Api(tags = "角色管理")
@Slf4j
public class RoleController {
    @Resource
    private RoleService roleService;

    @PostMapping("/add")
    @ApiOperation(value = "添加角色")
    @OperatorLogAnnotation(value = "添加角色")
    public CommonResult<Integer> addRole(@RequestBody RoleDTO roleDTO) {
        try {
            return CommonResult.success(roleService.addRole(roleDTO));
        } catch (Exception ex) {
            return CommonResult.error(ex.getMessage());
        }
    }

    @PostMapping("/delete")
    @ApiOperation(value = "删除角色")
    @OperatorLogAnnotation(value = "删除角色")
    public CommonResult<Integer> deleteRole(@RequestParam(name = "id") Integer id) {
        try {
            return CommonResult.success(roleService.deleteRole(id), SysUserConstants.SUC_DELETE_ROLE_MSG);
        } catch (Exception ex) {
            return CommonResult.error(SysUserConstants.ERR_DELETE_ROLE_MSG + ex.getMessage());
        }
    }

    @PostMapping("/update")
    @ApiOperation(value = "更新角色")
    @OperatorLogAnnotation(value = "更新角色")
    public CommonResult<Long> updateRole(@RequestBody RoleDTO roleDTO) {
        try {
            return CommonResult.success(roleService.updateRole(roleDTO), SysUserConstants.SUC_UPDATE_ROLE_MSG);
        } catch (Exception ex) {
            return CommonResult.error(ex.getMessage());
        }
    }

    /**
     * 查询角色信息集合
     * @return 角色集合
     */
    @GetMapping("/query")
    @ApiOperation(value = "查询角色")
    public CommonResult<List<Role>> query() {
        try {
            return CommonResult.success(roleService.getRoles(), SysUserConstants.SUC_QUERY_ROLE_MSG);
        } catch (ServerErrorException ex) {
            return CommonResult.error(ex.getMessage());
        } catch (Exception ex) {
            return CommonResult.error(SysUserConstants.ERR_QUERY_ROLE_MSG);
        }
    }

    /**
     * 根据角色id查询角色详细信息
     * @param id 角色ID
     * @return 角色信息
     */
    @GetMapping("/query/id")
    @ApiOperation(value = "查询特定角色")
    public CommonResult<RoleVO> query(@Validated @RequestParam(name = "id") Long id) {
        try {
            return CommonResult.success(roleService.getRole(id), SysUserConstants.SUC_QUERY_ROLE_MSG);
        } catch (ServerErrorException ex) {
            return CommonResult.error(ex.getMessage());
        } catch (Exception ex) {
            return CommonResult.error(SysUserConstants.ERR_QUERY_ROLE_MSG);
        }
    }
}

