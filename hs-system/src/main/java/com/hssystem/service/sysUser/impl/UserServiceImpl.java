package com.hssystem.service.sysUser.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hssystem.common.constant.SysUserConstants;
import com.hssystem.dto.sysUser.UserDTO;
import com.hssystem.mapper.sysUser.UserMapper;
import com.hssystem.model.sysUser.Role;
import com.hssystem.model.sysUser.User;
import com.hssystem.model.sysUser.UserRole;
import com.hssystem.service.sysUser.RoleService;
import com.hssystem.service.sysUser.UserRoleService;
import com.hssystem.service.sysUser.UserService;
import com.hssystem.utils.BeanUtils;
import com.hssystem.utils.TokenTool;
import com.hssystem.vo.sysUser.RoleVO;
import com.hssystem.vo.sysUser.UserVO;
import com.mysql.cj.util.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ServerWebInputException;

import javax.annotation.Resource;
import java.rmi.ServerException;
import java.util.Date;
import java.util.List;
import java.util.Objects;

import static com.hssystem.utils.MD5Utils.md5;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author xxxx
 * @since 2024-07-02
 */
@Service
@Slf4j
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Resource
    UserMapper mapper;

    @Resource
    private RoleService roleService;

    @Resource
    private UserRoleService userRoleService;

    @Override
    public UserVO login(UserDTO userDTO) {
        // 参数检查
        if (userDTO == null || StringUtils.isNullOrEmpty(userDTO.getAccount()) || StringUtils.isNullOrEmpty(userDTO.getPassword())) {
            log.warn("param is error");
            throw new ServerWebInputException(SysUserConstants.ERR_PARAMETER);
        }

        User user = selectUserByAccount(userDTO.getAccount());
        if (user == null) {
            log.warn("user is not exist, user account:{}", userDTO.getAccount());
            throw new ServerWebInputException(SysUserConstants.ERR_ACCOUNT_NOT_EXIST);
        }
        log.trace("user: {} | {} | {} | {} | {} | {}", user.getAccount(), userDTO.getPassword(), user.getCreateTime()
                , userDTO.getPassword() + user.getCreateTime(),
                md5(userDTO.getPassword() + user.getCreateTime()), user.getPassword());

        if (!md5(userDTO.getPassword() + user.getCreateTime()).equals(user.getPassword())) {
            log.warn("password error, user account:{}", userDTO.getAccount());
            throw new ServerWebInputException(SysUserConstants.ERR_LOGIN_PASSWORD_MSG);
        }
        // 记录登录时间
        user.setLastLogin(new Date());
        this.updateById(user);

        UserVO vo = new UserVO();

        BeanUtils.copyProperties(user,vo);

        vo.setUserId(user.getId());

        UserRole userRole = userRoleService.getRoleIdByUserId(vo.getUserId());
        vo.setRoleId(userRole.getRoleId());

        return vo;
    }


    @Override
    public int addUser(UserDTO userDTO) {
        // 参数检查
        if (userDTO == null || StringUtils.isNullOrEmpty(userDTO.getAccount())
                || StringUtils.isNullOrEmpty(userDTO.getPassword())) {
            log.warn("param is error");
            throw new ServerWebInputException(SysUserConstants.ERR_PARAMETER);
        }

        // 查验用户是否存在
        User user = selectUserByAccount(userDTO.getAccount());
        if (user != null) {
            log.warn("user already exist, {} | {}", user.getId(), user.getAccount());
            throw new ServerWebInputException(SysUserConstants.ALREADY_EXIST);
        }

        // 没有设置权限, 或者权限不存在, 则设定默认权限
        RoleVO vo = roleService.getRole(userDTO.getRoleId());
        if (userDTO.getRoleId() == null || vo == null) {
            userDTO.setRoleId(1L);
        }

        // 用户信息
        user = new User();
        user.setUserName(userDTO.getUserName());
        user.setAccount(userDTO.getAccount());
        user.setDetails(userDTO.getDetails());
        user.setCreateTime(new Date());

        log.info("user: {} | {} | {} | {} | {}", user.getAccount(), userDTO.getPassword(), user.getCreateTime()
                , userDTO.getPassword() + user.getCreateTime(),
                md5(userDTO.getPassword() + user.getCreateTime()));

        user.setPassword(md5(userDTO.getPassword() + user.getCreateTime()));
        user.setStatus(0);

        int userId = mapper.insert(user);
        log.info("add user success, {} | {}", userDTO.getUserId(), userDTO.getAccount());
        if (userId > 0) {
            UserRole userRole = new UserRole();
            userRole.setUserId(user.getId());
            userRole.setRoleId(userDTO.getRoleId());
            userRoleService.save(userRole);  // 添加用户角色表
            log.info("update user role success, {} | {} | {}", userDTO.getUserId(), userDTO.getAccount(), userDTO.getRoleId());
        }
        return userId;
    }


    @Override
    public Long updateUser(UserDTO userDTO) {
        if (userDTO == null || userDTO.getUserId() == null || StringUtils.isNullOrEmpty(userDTO.getAccount())) {
            log.warn("param is error");
            throw new ServerWebInputException(SysUserConstants.ERR_PARAMETER);
        }

        // 查验用户是否存在
        User user = mapper.selectById(userDTO.getUserId());
        if (user == null) {
            log.warn("user is not exist, {} | {}", userDTO.getUserId(), userDTO.getUserName());
            throw new ServerWebInputException(SysUserConstants.ERR_ACCOUNT_NOT_EXIST);
        }

        // account 修改
        if (!user.getAccount().equals(userDTO.getAccount())) {
            // 检测修改的account是否存在
            User userByAccount = selectUserByAccount(userDTO.getAccount());
            if (Objects.nonNull(userByAccount)) {
                log.warn("account is exist, user account:{}", userByAccount.getAccount());
                throw new ServerWebInputException(SysUserConstants.ERR_ACCOUNT_NOT_EXIST);
            }

            log.debug("modify Account： {} -> {}", user.getAccount(), userDTO.getAccount());
            user.setAccount(userDTO.getAccount());
        }

        // 用户名修改
        if (!user.getUserName().equals(userDTO.getUserName())) {
            log.debug("modify UserName： {} -> {}", user.getUserName(), userDTO.getUserName());
            user.setUserName(userDTO.getUserName());
        }

//        // 用户密码修改
//        if (!user.getPassword().equals(md5(userDTO.getPassword() + user.getCreateTime()))) {
//            log.debug("modify Password： {} -> {}", user.getPassword(), md5(userDTO.getPassword() + user.getCreateTime()));
//            user.setPassword(md5(userDTO.getPassword() + user.getCreateTime()));
//        }
        user.setDetails(userDTO.getDetails());

        // 更新数据库
        // 避免和登录时修改登录时间，不在数据库中设置字段更新，手动赋值
        user.setUpdateTime(new Date());
        mapper.updateById(user);

        // 角色变更
        UserRole userRole = userRoleService.getRoleIdByUserId(user.getId());
        if (userRole != null && userDTO.getRoleId() != null && userRole.getRoleId().intValue() != userDTO.getRoleId().intValue()) {
            log.debug("modify Role： {} -> {}", userRole.getRoleId().intValue(), userDTO.getRoleId().intValue());
            userRole.setRoleId(userDTO.getRoleId());
            if (!userRoleService.updateById(userRole)) {
                log.warn("update user role failed, userId: {}", user.getId());
                throw new ServerWebInputException(SysUserConstants.ERR_UPDATE_ROLE_MSG);
            }
        }

        log.info("update user success, userId: {}", user.getId());
        return user.getId();
    }


    @Override
    public Long deleteUser(Integer userId) {
        if (userId == null || userId <= 0) {
            log.warn("param error");
            throw new ServerWebInputException(SysUserConstants.ERR_PARAMETER);
        }

        User user = mapper.selectById(userId);
        if (user == null) {
            log.warn("user not exist, userId: {}", userId);
            throw new ServerWebInputException(SysUserConstants.ERR_ACCOUNT_NOT_EXIST);
        } else {
            user.setStatus(-1); // 删除
        }
        mapper.updateById(user);
        log.info("delete user success, userId: {}", userId);
        return user.getId();
    }


    @Override
    public Long changePassword(Long adminId, Long id, String oldPassword, String newPassword) {
        //参数检查
        if (id == null || id.intValue() <= 0 || StringUtils.isNullOrEmpty(newPassword)) {
            log.warn("param error");
            throw new ServerWebInputException(SysUserConstants.ERR_PARAMETER);
        }

        // 用户检查
        User user = mapper.selectById(id);
        if (user == null) {
            log.warn("user not exist, userId: {}", id);
            throw new ServerWebInputException(SysUserConstants.ERR_ACCOUNT_NOT_EXIST);
        }

        if ((adminId == null || adminId <= 0) && !StringUtils.isNullOrEmpty(oldPassword)) {
            // 用户自己修改密码
            if (user.getPassword().equals(md5(oldPassword + user.getCreateTime()))) {
                user.setPassword(md5(newPassword + user.getCreateTime()));
                mapper.updateById(user);
                log.info("modify password success, userId: {}", id);
                return user.getId();
            } else {
                log.warn("old password error, userId: {}", id);
                throw new ServerWebInputException(SysUserConstants.ERR_OLD_PASSWORD_MSG);
            }
        } else {
            //管理员重置密码
            user.setPassword(md5(newPassword + user.getCreateTime()));
            mapper.updateById(user);
            log.info("reset password success, userId: {}", id);
            return user.getId();
        }
    }


    /**
     * 通过用户账号查询用户信息
     *
     * @param account
     * @return 用户信息
     * @throws ServerException 查询数据库异常
     */
    private User selectUserByAccount(String account) {
        if (!StringUtils.isNullOrEmpty(account)) {
            try {
                LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
                queryWrapper.eq(User::getAccount, account);
                queryWrapper.ge(User::getStatus, 0);
                return mapper.selectOne(queryWrapper);
            } catch (Exception e) {
                throw new ServerWebInputException(SysUserConstants.ERR_ACCESSDB);
            }
        }
        return null;
    }

    @Override
    public List<UserVO> queryUsers() {
        return mapper.selectUsers();
    }

    @Override
    public UserVO queryUserByUserId(Integer id) {
        return mapper.selectUserInfoByUserId(id);
    }

    public User queryUserByAccount(String account) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getAccount,account);
        return mapper.selectOne(wrapper);
    }

    @Override
    public User queryUserByToken(String token) {
        return null;
//        if (token == null || token.isEmpty())return null;
//        AttackRunnerVO vo = TokenTool.getUserToken(token);
//        if (vo == null || vo.getAccount() == null)return null;
//        return queryUserByAccount(vo.getAccount());
    }
}
