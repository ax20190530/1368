package com.hssystem.controller.bganAttack;


import com.hssystem.annotation.OperatorLogAnnotation;
import com.hssystem.common.base.CommonResult;
import com.hssystem.model.bganAttack.AttackRunnerStatus;
import com.hssystem.service.bganAttack.AttackRunnerStatusService;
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
 * @since 2024-07-19
 */
@RestController
@RequestMapping("/bgan_attack/attack_runner_status")
@Slf4j
@Api(tags = "攻击启停数据状态参照表")
public class AttackRunnerStatusController {

    @Resource
    private AttackRunnerStatusService service;

    @GetMapping("/getList")
    @ApiOperation(value = "获取攻击启停数据状态参照表")
    public CommonResult<List<AttackRunnerStatus>> getList(){
        return CommonResult.success(service.getList());
    }

    @GetMapping("/getAttackRunnerStatusByStatus")
    @ApiOperation(value = "根据status获取攻击启停数据状态")
    public CommonResult<String> getByStatus(Integer status){
        return CommonResult.success(service.getByStatus(status));
    }

}

