package com.hssystem.common.kafka.controller;

import com.hssystem.common.base.CommonResult;
import com.hssystem.common.kafka.model.ControlChannel;
import com.hssystem.common.kafka.model.ControlSpotBeam;
import com.hssystem.common.kafka.model.SimulateUserParamResp;
import com.hssystem.common.kafka.model.StationConfig;
import com.hssystem.common.kafka.service.ProducerService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
@RequestMapping("/kafka/producer")
@Api(tags = "kafka生产者操作")
public class ProducerController {

    @Resource
    private ProducerService service;

    @PostMapping("/commandControlChannel")
    @ApiOperation(value = "发送控守通道指令")
    public CommonResult<String> commandControlChannel(@RequestBody ControlChannel controlChannel){
        if (service.commandControlChannel(controlChannel))return CommonResult.success();
        else return CommonResult.error();
    }

    @PostMapping("/commandControlSpotBeam")
    @ApiOperation(value = "发送控制波束指令")
    public CommonResult<String> commandControlSpotBeam(@RequestBody ControlSpotBeam controlSpotBeam){
        if (service.commandControlSpotBeam(controlSpotBeam))return CommonResult.success();
        else return CommonResult.error();
    }

    @PostMapping("/commandSafetyParam")
    @ApiOperation(value = "发送安全参数")
    public CommonResult<String> commandSafetyParam(@RequestBody SimulateUserParamResp simulateUserParamResp){
        if (service.commandSafetyParam(simulateUserParamResp))return CommonResult.success();
        else return CommonResult.error();
    }

    @PostMapping("/commandStation")
    @ApiOperation(value = "发送安全参数")
    public CommonResult<String> commandStation(@RequestBody StationConfig stationConfig){
        if (service.commandStation(stationConfig))return CommonResult.success();
        else return CommonResult.error();
    }

}
