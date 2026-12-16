package com.hssystem.mapper.sysUser;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hssystem.common.constant.DataSourceConstants;
import com.hssystem.model.sysUser.User;
import com.hssystem.vo.sysUser.UserVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author xxxx
 * @since 2024-07-02
 */
@Mapper
@DS(DataSourceConstants.SYS_USER)
public interface UserMapper extends BaseMapper<User> {
    /**
     * 查询特定用户
     * @param userId 用户ID
     * @return 用户信息
     */
    UserVO selectUserInfoByUserId(@Param("userId") Integer userId);

    //IPage<UserVO> page(IPage<UserVO> page,@Param("userId") Integer userId);

    /**
     * 查询所有用户
     * @return 用户信息集合
     */
    List<UserVO> selectUsers();
}
