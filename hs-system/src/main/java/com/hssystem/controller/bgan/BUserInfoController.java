package com.hssystem.controller.bgan;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.hssystem.annotation.OperatorLogAnnotation;
import com.hssystem.common.base.CommonResult;
import com.hssystem.dto.bgan.BUserInfoQueryDTO;
import com.hssystem.dto.bgan.BUserInfoSaveDTO;
import com.hssystem.model.bgan.BUserInfo;
import com.hssystem.service.bgan.BUserInfoService;
import com.hssystem.utils.TokenTool;
import com.hssystem.vo.bgan.BUserInfoVO;
import com.hssystem.vo.sysUser.UserVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * <p>
 * 前端控制器
 * </p>
 *
 * @author xxxx
 * @since 2024-11-06
 */
@RestController
@RequestMapping("/b-user-info")
@Api(tags = "目标用户管理")
public class BUserInfoController {

    @Resource
    private BUserInfoService service;


    @PostMapping("/page")
    @ApiOperation(value = "分页查询")
    public CommonResult<IPage<BUserInfoVO>> page(@RequestBody BUserInfoQueryDTO queryDTO) {
        return CommonResult.success(service.page(queryDTO));
    }

    @PostMapping("/edit")
    @ApiOperation(value = "保存编辑")
    @OperatorLogAnnotation(value = "目标用户管理保存编辑")
    public CommonResult edit(@RequestHeader("Authorization") String token,@RequestBody BUserInfoSaveDTO saveDTO) {
        service.edit(TokenTool.getUserToken(token, UserVO.class),saveDTO);
        return CommonResult.success();
    }

    @GetMapping("/getById")
    @ApiOperation(value = "根据ID查询")
    public CommonResult<BUserInfo> getById(@RequestParam("id") Integer id) {
        return CommonResult.success(service.getById(id));
    }

    @GetMapping("/selectDeviceGroupDevice")
    @ApiOperation(value = "查询设备IMEI集合")
    public CommonResult<List<String>> selectDeviceGroupDevice() {
        return CommonResult.success(service.selectDeviceGroupDevice());
    }

    @GetMapping("/selectImsiGroupImsi")
    @ApiOperation(value = "查询IMSI号集合")
    public CommonResult<List<String>> selectImsiGroupImsi() {
        return CommonResult.success(service.selectImsiGroupImsi());
    }

    @GetMapping("/del")
    @ApiOperation(value = "删除用户")
    @OperatorLogAnnotation(value = "目标用户管理删除用户")
    public CommonResult del(@RequestParam("id") Long id) {
        service.removeBUserById(id);
        return CommonResult.success();
    }


}

