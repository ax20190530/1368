package com.hssystem.controller.bganAttack;


import com.hssystem.common.base.CommonResult;
import com.hssystem.dto.bganAttack.AttackChannelDTO;
import com.hssystem.model.bganAttack.AttackChannel;
import com.hssystem.service.bganAttack.AttackChannelService;
import com.hssystem.vo.bganAttack.AttackChannelVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author xxxx
 * @since 2025-03-06
 */
@RestController
@RequestMapping("/bgan_attack/attack_channel")
@Slf4j
@Api(tags = "攻击通道")
public class AttackChannelController {

    @Resource
    AttackChannelService service;

    @GetMapping("getChannelNo")
    @ApiOperation(value = "获取可用侦察攻击通道")
    public CommonResult<Integer> getChannelNo(){
        return CommonResult.success(service.getChannelNo());
    }


    @PostMapping("updateByChannelNo")
    @ApiOperation(value = "根据通道号更新攻击通道数据")
    public CommonResult<AttackChannelVO> updateByChannelNo(@RequestBody AttackChannel channel){
        return CommonResult.success(service.updateByChannelNo(channel));
    }

    @GetMapping("getVoList")
    @ApiOperation(value = "获取攻击通道数据列表")
    public CommonResult<List<AttackChannelVO>> getVoList(){
        return CommonResult.success(service.getVoList());
    }

}

