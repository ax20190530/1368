package com.hssystem.service.sysUser;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hssystem.dto.sysUser.UserDTO;
import com.hssystem.model.sysUser.User;
import com.hssystem.vo.sysUser.UserVO;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author xxxx
 * @since 2024-07-02
 */
public interface UserService extends IService<User> {

    /**
     * 用户登录
     * @param userDTO 用户登录信息，主要包括用户名和密码
     * @return 用户详细信息
     */
    UserVO login(UserDTO userDTO);

    /**
     * 新增用户
     * @param userDTO 新增用户信息
     * @return 添加用户ID
     */
    int addUser(UserDTO userDTO);

    /**
     * 更新用户
     * @param userDTO 用户更新信息
     * @return 更新用户ID
     */
    Long updateUser(UserDTO userDTO);

    /**
     * 删除用户
     * @param id 删除用户ID
     * @return 删除用户ID
     */
    Long deleteUser(Integer id);

    /**
     * 修改用户密码
     * @param adminId   存在时表示管理源重置用户密码， 不存在时表示用户自己修改密码
     * @param id 用户ID
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     * @return 返回用户ID
     */
    Long changePassword(Long adminId, Long id, String oldPassword, String newPassword);

    /**
     * 查询所有用户
     * @return 用户集合
     */
    List<UserVO> queryUsers();

    /**
     * 根据用户ID查询用户信息
     * @return 用户信息
     */
    UserVO queryUserByUserId(Integer id);

    User queryUserByToken(String token);
}
