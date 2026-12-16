package com.hssystem.service.sysUser;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hssystem.model.sysUser.RolePermission;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author xxxx
 * @since 2024-07-02
 */
public interface RolePermissionService extends IService<RolePermission> {
   /**
    * 根据RoleId 新增或者更新角色对应的权限信息
    * @param roleId 角色id
    * @param permissionIds  权限集合
    * @return 更新权限是否成功
    */
   boolean updateByRoleId(Long roleId, List<Long> permissionIds);

   /**
    * 删除对应角色的所有权限信息
    * @param roleId 角色id
    * @return 删除角色是否成功
    */
   boolean deleteByRoleId(Long roleId);

   /**
    * 查询角色的权限集合
    * @param roleId 角色id
    * @return 权限集合
    */
   List<Long> queryPermissionIdsByRoleId(Long roleId);
}
