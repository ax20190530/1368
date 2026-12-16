package com.hssystem.controller.sysUser;


import com.hssystem.annotation.OperatorLogAnnotation;
import com.hssystem.common.base.CommonResult;
import com.hssystem.common.base.LoginResult;
import com.hssystem.common.constant.SysUserConstants;
import com.hssystem.dto.sysUser.UserDTO;
import com.hssystem.service.sysUser.UserService;
import com.hssystem.vo.sysUser.UserVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

import static com.hssystem.utils.TokenTool.getToken;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author xxxx
 * @since 2024-07-02
 */
@RestController
@RequestMapping("/sys_user/user")
@Api(tags = "用户管理")
@Slf4j
public class UserController {

    @Resource
    private UserService userService;

    @GetMapping("/login")
    @ApiOperation(value = "登录")
    @OperatorLogAnnotation(value = "登录")
    public LoginResult<UserVO> login(UserDTO userDTO) {
        try {
            UserVO userVO = userService.login(userDTO);
            return LoginResult.success(userVO, getToken(userVO));
        } catch (Exception e) {
            return LoginResult.error(SysUserConstants.ERR_LOGIN_MSG);
        }
    }

    @PostMapping("/add")
    @ApiOperation(value = "添加用户")
    @OperatorLogAnnotation(value = "添加用户")
    public CommonResult<Integer> addUser(@RequestBody UserDTO userDTO) {
        try {
            return CommonResult.success(userService.addUser(userDTO), SysUserConstants.SUC_REGISTER_ACCOUNT_MSG);
        } catch (Exception ex) {
            return CommonResult.error(SysUserConstants.ERR_REGISTER_ACCOUNT_MSG + ex.getMessage());
        }
    }

    @PostMapping("/update")
    @ApiOperation(value = "更新用户")
    @OperatorLogAnnotation(value = "更新用户")
    public CommonResult<Long> updateUser(@RequestBody UserDTO userDTO) {
        try {
            return CommonResult.success(userService.updateUser(userDTO), SysUserConstants.SUC_EDIT_ACCOUNT_MSG);
        } catch (Exception ex) {
            return CommonResult.error(SysUserConstants.ERR_EDIT_ACCOUNT_MSG + ex.getMessage());
        }
    }

    @PostMapping("/delete")
    @ApiOperation(value = "删除用户")
    @OperatorLogAnnotation(value = "删除用户")
    public CommonResult<Long> deleteUser(@RequestParam(name = "id") Integer id) {
        try {
            return CommonResult.success(userService.deleteUser(id), SysUserConstants.SUC_DELETE_ACCOUNT_MSG);
        } catch (Exception ex) {
            return CommonResult.error(SysUserConstants.ERR_DELETE_ACCOUNT_MSG + ex.getMessage());
        }
    }

    @PostMapping("/resetPassword")
    @ApiOperation(value = "重置密码")
    @OperatorLogAnnotation(value = "重置密码")
    public CommonResult<Long> resetPassword(@RequestBody UserDTO userDTO){
        try {
            return CommonResult.success(userService.changePassword(userDTO.getAdminId(), userDTO.getUserId(), null, userDTO.getPassword()),
                    SysUserConstants.SUC_MODIFY_PASSWORD_MSG);
        } catch (Exception ex) {
            return CommonResult.error(SysUserConstants.ERR_MODIFY_PASSWORD_MSG + ex.getMessage());
        }
    }

    @PostMapping("/changePassword")
    @ApiOperation(value = "修改密码")
    @OperatorLogAnnotation(value = "修改密码")
    public CommonResult<Long> changePassword(@RequestBody UserDTO userDTO) {
        try {
            return CommonResult.success(userService.changePassword(null, userDTO.getUserId(), userDTO.getOldPassword(), userDTO.getPassword()),
                    SysUserConstants.SUC_MODIFY_PASSWORD_MSG);
        } catch (Exception ex) {
            return CommonResult.error(SysUserConstants.ERR_MODIFY_PASSWORD_MSG + ex.getMessage());
        }
    }

    @GetMapping("/query")
    @ApiOperation(value = "查询用户")
    public CommonResult<List<UserVO>> query() {
        try {
            return CommonResult.success(userService.queryUsers(), SysUserConstants.SUC_QUERY_ACCOUNT_MSG);
        } catch (Exception ex) {
            return CommonResult.error(SysUserConstants.ERR_QUERY_ACCOUNT_MSG + ex.getMessage());
        }
    }

    @GetMapping("/query/id")
    @ApiOperation(value = "查询特定用户")
    public CommonResult<UserVO> query(@RequestParam(name = "userId") Integer useId) {
        try {
            return CommonResult.success(userService.queryUserByUserId(useId), SysUserConstants.SUC_QUERY_ACCOUNT_MSG);
        } catch (Exception ex) {
            return CommonResult.error(SysUserConstants.ERR_QUERY_ACCOUNT_MSG + ex.getMessage());
        }
    }

}

