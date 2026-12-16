package com.hssystem.controller.bganAttack;


import com.hssystem.annotation.OperatorLogAnnotation;
import com.hssystem.common.base.CommonResult;
import com.hssystem.common.kafka.model.KafkaRunnerStatus;
import com.hssystem.dto.bganAttack.AttackRunnerDTO;
import com.hssystem.model.bganAttack.AttackRunner;
import com.hssystem.service.bganAttack.AttackRunnerService;
import com.hssystem.validation.bganAttack.UpdateRunnerGroup;
import com.hssystem.vo.bganAttack.AttackRunnerVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * <p>
 * 攻击模式运行记录信息， 包括攻击启停时间， 以及攻击时设备所在位置信息， 配置信息等等 前端控制器
 * </p>
 *
 * @author xxxx
 * @since 2024-07-04
 */
@RestController
@RequestMapping("/bgan_attack/attack_runner")
@Slf4j
@Api(tags = "攻击启停数据")
public class AttackRunnerController {

    @Resource
    AttackRunnerService service;

    @GetMapping("get")
    @ApiOperation(value = "获取攻击模式状态")
    public CommonResult<AttackRunner> get(){
        return CommonResult.success(service.get());
    }

    @GetMapping("getVO")
    @ApiOperation(value = "获取攻击模式状态")
    public CommonResult<AttackRunnerVO> getVO(){
        return CommonResult.success(service.getVO());
    }

    @GetMapping("getKafkaRunnerStatus")
    @ApiOperation(value = "获取Kafka内攻击模式状态")
    public CommonResult<KafkaRunnerStatus> getKafkaRunnerStatus(){
        return CommonResult.success(service.getKafkaRunnerStatus());
    }

    @PostMapping("saveRunner")
    @ApiOperation(value = "启动攻击模式状态")
    @OperatorLogAnnotation(value = "启动攻击模式状态")
    public CommonResult<AttackRunnerVO> saveRunner(@RequestBody AttackRunnerDTO dto){
        return CommonResult.success(service.saveRunner(dto));
    }

    @PostMapping("updateRunner")
    @ApiOperation(value = "停止攻击模式状态")
    @OperatorLogAnnotation(value = "停止攻击模式状态")
    public CommonResult<AttackRunnerVO> updateRunner(@Validated(UpdateRunnerGroup.class)@RequestBody AttackRunnerDTO dto){
        return CommonResult.success(service.updateRunner(dto));
    }

}

