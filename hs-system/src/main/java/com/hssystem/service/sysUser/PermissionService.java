package com.hssystem.service.sysUser;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hssystem.model.sysUser.Permission;
import com.hssystem.vo.sysUser.PermissionVO;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author xxxx
 * @since 2024-07-02
 */
public interface PermissionService extends IService<Permission> {
    /**
     * 获取所有权限信息，返回树形结构
     * @return 所有权限集合
     */
    List<PermissionVO> getAllPermission();

    /**
     * 返回所有权限信息和URL
     * @return 所有权限信息中的URL
     */
    List<Permission> getAllPermissionUrl();

    /**
     * 根据url获取Id
     */
    Long queryIdByUrl(String url);

    /**
     * 获取模块名称
     * @param permissionId
     * @return
     */
    String GetMenuName(int permissionId);
}
