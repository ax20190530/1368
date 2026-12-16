package com.hssystem.service.sysUser;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hssystem.dto.sysUser.RoleDTO;
import com.hssystem.model.sysUser.Role;
import com.hssystem.vo.sysUser.RoleVO;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author xxxx
 * @since 2024-07-02
 */
public interface RoleService extends IService<Role> {
  /**
   * 添加角色
   * @param roleDTO 添加角色，请求信息
   * @return 返回新增角色ID
   */
  Integer addRole(RoleDTO roleDTO);

  /**
   * 更新角色
   * @param roleDTO 更新角色，请求信息
   * @return 返回更新角色ID
   */
  Long updateRole(RoleDTO roleDTO);

  /**
   * 删除角色
   * @param roleId 角色ID
   * @return 返回删除角色ID
   */
  Integer deleteRole(Integer roleId);

  /**
   * 获取特定角色信息具体信息
   * @param roleId 角色ID
   * @return 角色信息
   */
  RoleVO getRole(Long roleId);

  /**
   * 获取所有角色
   * @return 返回所有角色集合
   */
  List<Role> getRoles();
}
