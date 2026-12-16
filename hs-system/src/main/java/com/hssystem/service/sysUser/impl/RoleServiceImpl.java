package com.hssystem.service.sysUser.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hssystem.common.constant.SysUserConstants;
import com.hssystem.dto.sysUser.RoleDTO;
import com.hssystem.mapper.sysUser.RoleMapper;
import com.hssystem.model.sysUser.Role;
import com.hssystem.service.sysUser.RolePermissionService;
import com.hssystem.service.sysUser.RoleService;
import com.hssystem.utils.BeanUtils;
import com.hssystem.vo.sysUser.RoleVO;
import com.mysql.cj.util.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ServerWebInputException;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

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
public class RoleServiceImpl extends ServiceImpl<RoleMapper, Role> implements RoleService {

    @Resource
    RoleMapper mapper;

    @Resource
    private RolePermissionService rolePermissionService;

    @Override
    public Integer addRole(RoleDTO roleDTO) {
        Role role = new Role();
        role.setName(roleDTO.getName());
        role.setDetails(roleDTO.getDetails());
        int roleId = mapper.insert(role);
        if (rolePermissionService.updateByRoleId(role.getId(), roleDTO.getPermissionIds())) {
            log.debug("Add permission success for roleId:{}", roleId);
        } else {
            log.error("Add permission failed for roleId:{}", roleId);
        }
        return roleId;
    }

    @Override
    public Long updateRole(RoleDTO roleDTO) {
        if (roleDTO == null || roleDTO.getId() == null) {
            throw new ServerWebInputException(SysUserConstants.ERR_PARAMETER);
        }
        // 检查角色
        Role role = mapper.selectById(roleDTO.getId());
        if (role == null) {
            throw new ServerWebInputException(SysUserConstants.ERR_ROLE_NOT_EXIST_MSG);
        }

        // 角色名称变更
        if (!StringUtils.isNullOrEmpty(roleDTO.getName()) && !roleDTO.getName().equals(role.getName())) {
            role.setName(roleDTO.getName());
        }

        // 状态更新
        if (roleDTO.getStatus() != null && !roleDTO.getStatus().equals(role.getStatus())) {
            role.setStatus(roleDTO.getStatus());
        }

        // 角色名称变更
        if ((!StringUtils.isNullOrEmpty(roleDTO.getDetails()) && !roleDTO.getDetails().equals(role.getDetails()))
                || (!StringUtils.isNullOrEmpty(role.getDetails()) && !role.getDetails().equals(roleDTO.getDetails()))) {
            role.setDetails(roleDTO.getDetails());
        }

        mapper.updateById(role);
        if (rolePermissionService.updateByRoleId(role.getId(), roleDTO.getPermissionIds())) {
            log.debug("Update permission success for roleId:{}", role.getId());
        } else {
            log.error("Update permission failed for roleId:{}", role.getId());
        }
        return roleDTO.getId();
    }

    @Override
    public Integer deleteRole(Integer roleId) {
        Role role = mapper.selectById(roleId);
        if (role == null) {
            throw new ServerWebInputException(SysUserConstants.ERR_ROLE_NOT_EXIST_MSG);
        }
        mapper.deleteById(role);

        // 物理删除
        if(rolePermissionService.deleteByRoleId(role.getId())){
            log.info("success remove permission by role id:{}", roleId);
        }

        return roleId;
    }

    @Override
    public RoleVO getRole(Long roleId) {
        Role role = mapper.selectById(roleId);
        if (role == null) {
            throw new ServerWebInputException(SysUserConstants.ERR_ROLE_NOT_EXIST_MSG);
        }
        RoleVO vo = new RoleVO();
        BeanUtils.copyProperties(role,vo);
        vo.setPermissionIds(rolePermissionService.queryPermissionIdsByRoleId(role.getId()));
        return vo;
    }

    @Override
    public List<Role> getRoles() {
        return mapper.selectList(null);
    }
}
