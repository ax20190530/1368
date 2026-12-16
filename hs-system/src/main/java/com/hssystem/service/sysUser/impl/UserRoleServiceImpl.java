package com.hssystem.service.sysUser.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hssystem.mapper.sysUser.UserRoleMapper;
import com.hssystem.model.sysUser.UserRole;
import com.hssystem.service.sysUser.UserRoleService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;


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
public class UserRoleServiceImpl extends ServiceImpl<UserRoleMapper, UserRole> implements UserRoleService {

    @Resource
    UserRoleMapper mapper;

    public UserRole getRoleIdByUserId(Long userId) {
        return mapper.selectOne(new LambdaQueryWrapper<UserRole>().eq(UserRole::getUserId, userId));
    }
}
