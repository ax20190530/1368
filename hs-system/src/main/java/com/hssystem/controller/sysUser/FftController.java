package com.hssystem.controller.sysUser;


import com.hssystem.common.base.CommonResult;
import com.hssystem.common.constant.Constants;
import com.hssystem.dto.system.FftDataDTO;
import com.hssystem.service.sysUser.FftService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author xxxx
 * @since 2024-11-25
 */
@RestController
@RequestMapping("/fft")
@Api(tags = "FFT相关")
public class FftController {

    @Resource
    private FftService fftService;

    @PostMapping("setting")
    @ApiOperation(value = "设置FFT")
    public CommonResult<String> setting(@RequestBody FftDataDTO dto) {
        try {
            //向7045设置FFT
            fftService.setting(dto);
            return CommonResult.success(Constants.OPERATOR_SUCCESS);
        } catch (Exception e) {
            return CommonResult.error(Constants.OPERATOR_ERROR + e.getMessage());
        }
    }

}

