package com.hssystem.controller.bganAttack;


import com.hssystem.annotation.OperatorLogAnnotation;
import com.hssystem.common.base.CommonResult;
import com.hssystem.model.bganAttack.AdsorbUser;
import com.hssystem.service.bganAttack.AdsorbUserService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author xxxx
 * @since 2024-11-02
 */
@RestController
@RequestMapping("/adsorb_user")
@Slf4j
@Api(tags = "Ⅱ型吸附用户")
public class AdsorbUserController {

    @Resource
    AdsorbUserService service;

    @GetMapping("getAdsorbUserList")
    @ApiOperation(value = "获取吸附用户的列表")
    public CommonResult<List<AdsorbUser>> getAdsorbUserList(){
        return CommonResult.success(service.getAdsorbUserList());
    }


}

