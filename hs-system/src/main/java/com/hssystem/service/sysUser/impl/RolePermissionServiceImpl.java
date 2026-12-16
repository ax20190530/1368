package com.hssystem.service.sysUser.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hssystem.common.constant.DataSourceConstants;
import com.hssystem.common.constant.SysUserConstants;
import com.hssystem.mapper.sysUser.RolePermissionMapper;
import com.hssystem.model.sysUser.RolePermission;
import com.hssystem.service.sysUser.RolePermissionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ServerWebInputException;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author xxxx
 * @since 2024-07-02
 */
@Service
@Slf4j
@DS(DataSourceConstants.SYS_USER)
public class RolePermissionServiceImpl extends ServiceImpl<RolePermissionMapper, RolePermission> implements RolePermissionService {

    @Resource
    RolePermissionMapper mapper;

    @Override
    public boolean updateByRoleId(Long roleId, List<Long> permissionIds) {
        LambdaQueryWrapper<RolePermission> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(RolePermission::getRoleId, roleId);
        List<RolePermission> permissions = mapper.selectList(queryWrapper);
        if(permissions != null && !permissions.isEmpty()) {
            if(!deleteByRoleId(roleId)) {
                throw new ServerWebInputException(SysUserConstants.ERR_UPDATE_ROLE_MSG);
            }
        }

        List<RolePermission> newPermissions = new ArrayList<>();
        for (Long id : permissionIds) {
            RolePermission rolePermission = new RolePermission();
            rolePermission.setRoleId(roleId);
            rolePermission.setPermissionId(id);
            newPermissions.add(rolePermission);
        }

        return saveOrUpdateBatch(newPermissions);
    }

    @Override
    public boolean deleteByRoleId(Long roleId) {
        return this.remove(new LambdaQueryWrapper<RolePermission>().eq(RolePermission::getRoleId, roleId));
    }

    @Override
    public List<Long> queryPermissionIdsByRoleId(Long roleId) {
        LambdaQueryWrapper<RolePermission> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(RolePermission::getRoleId, roleId);
        List<RolePermission> rolePermissions = mapper.selectList(queryWrapper);
        if(Objects.isNull(rolePermissions) || rolePermissions.isEmpty()) {
            return null;
        }else {
            return rolePermissions.stream().map(RolePermission::getPermissionId).collect(Collectors.toList());
        }
    }
}
