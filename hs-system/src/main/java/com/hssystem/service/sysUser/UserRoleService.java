package com.hssystem.service.sysUser;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hssystem.model.sysUser.UserRole;


/**
 * <p>
 *  服务类
 * </p>
 *
 * @author xxxx
 * @since 2024-07-02
 */
public interface UserRoleService extends IService<UserRole> {

    UserRole getRoleIdByUserId(Long userId);
}
